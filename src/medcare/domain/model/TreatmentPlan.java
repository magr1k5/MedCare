package medcare.domain.model;

import medcare.domain.enums.StepStatus;
import medcare.domain.exception.PlanException;
import medcare.domain.policy.SequencePolicy;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/** Агрегат: владеет порядком этапов и не позволяет менять их в обход бизнес-правил. */
public class TreatmentPlan {

    private final UUID id;
    private final Patient patient;
    private String title;
    private final SequencePolicy sequencePolicy;
    private final ArrayList<PlanStep> steps;

    public TreatmentPlan(Patient patient, String title, SequencePolicy sequencePolicy) {
        this.id = UUID.randomUUID();
        this.patient = Objects.requireNonNull(patient, "Пациент не задан");
        this.title = requireText(title, "Название плана");
        this.sequencePolicy = Objects.requireNonNull(sequencePolicy, "Правило последовательности не задано");
        this.steps = new ArrayList<>();
    }

    public UUID getId() {
        return id;
    }

    public Patient getPatient() {
        return patient;
    }

    public String getTitle() {
        return title;
    }

    public void rename(String newTitle) {
        String oldTitle = this.title;
        this.title = requireText(newTitle, "Название плана");
    }

    public void updateStepDetails(UUID stepId, String newTitle, String newDescription) {
        PlanStep step = requireStep(stepId);
        step.updateDetails(newTitle, newDescription);
    }

    public SequencePolicy getSequencePolicy() {
        return sequencePolicy;
    }

    public List<PlanStep> getSteps() {
        return Collections.unmodifiableList(steps);
    }

    public void addStep(PlanStep step) {
        Objects.requireNonNull(step, "Этап не задан");
        if (findStep(step.getId()).isPresent()) {
            throw new PlanException("Этот этап уже добавлен в план");
        }
        if (!step.getResponsibleEmployee().canPerform(step)) {
            throw new PlanException("Сотрудник «" + step.getResponsibleEmployee().getFullName()
                    + "» не может выполнять этап типа «" + step.getTypeLabel() + "»");
        }
        steps.add(step);
    }

    public void removeStep(UUID stepId) {
        PlanStep step = requireStep(stepId);
        if (step.getStatus() != StepStatus.PLANNED) {
            throw new PlanException("Удалить можно только запланированный этап. Выполненные этапы остаются в истории.");
        }
        steps.remove(step);
    }

    /** Перемещение на одну позицию вверх/вниз; оба соседних этапа должны быть запланированы. */
    public void moveStep(UUID stepId, int direction) {
        if (direction != -1 && direction != 1) {
            throw new IllegalArgumentException("Направление должно быть -1 (вверх) или 1 (вниз)");
        }
        int currentIndex = indexOf(stepId);
        int targetIndex = currentIndex + direction;
        if (targetIndex < 0 || targetIndex >= steps.size()) {
            throw new PlanException("Этап уже находится на границе списка");
        }

        PlanStep current = steps.get(currentIndex);
        PlanStep neighbour = steps.get(targetIndex);
        if (current.getStatus() != StepStatus.PLANNED || neighbour.getStatus() != StepStatus.PLANNED) {
            throw new PlanException("Менять местами можно только два запланированных этапа. История выполнения не переставляется.");
        }

        Collections.swap(steps, currentIndex, targetIndex);
    }

    public boolean canStartStep(UUID stepId) {
        PlanStep step = requireStep(stepId);
        return sequencePolicy.canStart(this, step);
    }

    public void startStep(UUID stepId) {
        PlanStep step = requireStep(stepId);
        sequencePolicy.validateCanStart(this, step);
        step.start();
    }

    public void completeStep(UUID stepId, String resultNote) {
        PlanStep step = requireStep(stepId);
        step.complete(resultNote);
    }

    public void rescheduleStep(UUID stepId, LocalDateTime newDateTime) {
        PlanStep step = requireStep(stepId);
        LocalDateTime oldDateTime = step.getPlannedAt();
        step.reschedule(newDateTime);
    }

    /** Возвращает выполняемый этап, а если такого нет — первый ожидающий этап. */
    public Optional<PlanStep> currentStep() {
        Optional<PlanStep> active = steps.stream()
                .filter(step -> step.getStatus() == StepStatus.IN_PROGRESS)
                .findFirst();
        return active.isPresent() ? active : firstPendingStep();
    }

    public Optional<PlanStep> firstPendingStep() {
        return steps.stream()
                .filter(step -> step.getStatus() == StepStatus.PLANNED
                        || step.getStatus() == StepStatus.IN_PROGRESS)
                .findFirst();
    }

    public boolean hasStepInProgress() {
        return steps.stream().anyMatch(step -> step.getStatus() == StepStatus.IN_PROGRESS);
    }

    public Map<StepStatus, Long> getStatusSummary() {
        Map<StepStatus, Long> summary = new EnumMap<>(StepStatus.class);
        for (StepStatus status : StepStatus.values()) {
            summary.put(status, steps.stream().filter(step -> step.getStatus() == status).count());
        }
        return Collections.unmodifiableMap(summary);
    }

    private Optional<PlanStep> findStep(UUID stepId) {
        return steps.stream().filter(step -> step.getId().equals(stepId)).findFirst();
    }

    private PlanStep requireStep(UUID stepId) {
        return findStep(Objects.requireNonNull(stepId, "Идентификатор этапа не задан"))
                .orElseThrow(() -> new PlanException("Этап не найден в выбранном плане"));
    }

    private int indexOf(UUID stepId) {
        for (int i = 0; i < steps.size(); i++) {
            if (steps.get(i).getId().equals(stepId)) return i;
        }
        throw new PlanException("Этап не найден в выбранном плане");
    }

    private static String requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " обязательно(а) для заполнения");
        }
        return value.trim();
    }
}
