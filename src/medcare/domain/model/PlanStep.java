package medcare.domain.model;

import medcare.domain.enums.StepStatus;
import medcare.domain.exception.PlanException;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

/** Абстрактный этап лечения: общие данные и правила жизненного цикла. */
public abstract class PlanStep {

    private final UUID id;
    private String title;
    private String description;
    private StepStatus status;
    private LocalDateTime plannedAt;
    private final Employee responsibleEmployee;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;
    private String completionNote;

    protected PlanStep(String title, String description, LocalDateTime plannedAt,
                       Employee responsibleEmployee) {
        this.id = UUID.randomUUID();
        this.title = requireText(title, "Название этапа");
        this.description = description == null ? "" : description.trim();
        this.plannedAt = Objects.requireNonNull(plannedAt, "Дата и время этапа не заданы");
        this.responsibleEmployee = Objects.requireNonNull(responsibleEmployee, "Исполнитель не задан");
        this.status = StepStatus.PLANNED;
    }

    public UUID getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public StepStatus getStatus() {
        return status;
    }

    public LocalDateTime getPlannedAt() {
        return plannedAt;
    }

    public Employee getResponsibleEmployee() {
        return responsibleEmployee;
    }

    public LocalDateTime getStartedAt() {
        return startedAt;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public String getCompletionNote() {
        return completionNote;
    }

    void updateDetails(String title, String description) {
        ensurePlanned("Редактировать можно только запланированный этап");
        this.title = requireText(title, "Название этапа");
        this.description = description == null ? "" : description.trim();
    }

    void reschedule(LocalDateTime newDateTime) {
        ensurePlanned("Переносить можно только запланированный этап");
        this.plannedAt = Objects.requireNonNull(newDateTime, "Новая дата не задана");
    }

    /** Жизненный цикл вызывается через TreatmentPlan, который проверяет последовательность. */
    final void start() {
        transitionTo(StepStatus.IN_PROGRESS);
        this.startedAt = LocalDateTime.now();
    }

    final void complete(String note) {
        if (note == null || note.isBlank()) {
            throw new PlanException("Для завершения этапа необходимо добавить результат или примечание");
        }
        transitionTo(StepStatus.COMPLETED);
        this.completionNote = note.trim();
        this.completedAt = LocalDateTime.now();
    }

    private void transitionTo(StepStatus nextStatus) {
        if (!status.canTransitionTo(nextStatus)) {
            throw new PlanException("Недопустимый переход этапа: «" + status.getDisplayName()
                    + "» → «" + nextStatus.getDisplayName() + "»");
        }
        this.status = nextStatus;
    }

    private void ensurePlanned(String message) {
        if (status != StepStatus.PLANNED) {
            throw new PlanException(message);
        }
    }

    protected static String requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " обязательно(а) для заполнения");
        }
        return value.trim();
    }

    public abstract String getTypeLabel();


    @Override
    public String toString() {
        return title + " (" + status.getDisplayName() + ")";
    }
}
