package medcare.domain.policy;

import medcare.domain.enums.StepStatus;
import medcare.domain.exception.OutOfOrderException;
import medcare.domain.exception.PlanException;
import medcare.domain.model.PlanStep;
import medcare.domain.model.TreatmentPlan;

public class StrictSequencePolicy implements SequencePolicy {

    @Override
    public boolean canStart(TreatmentPlan plan, PlanStep targetStep) {
        return !plan.hasStepInProgress()
                && targetStep.getStatus() == StepStatus.PLANNED
                && plan.firstPendingStep()
                .map(expected -> expected.getId().equals(targetStep.getId()))
                .orElse(false);
    }

    @Override
    public void validateCanStart(TreatmentPlan plan, PlanStep targetStep) {
        if (plan.hasStepInProgress()) {
            throw new PlanException("Сначала завершите текущий этап лечения");
        }

        PlanStep expected = plan.firstPendingStep()
                .orElseThrow(() -> new PlanException("В плане нет незавершённых этапов"));

        if (targetStep.getStatus() != StepStatus.PLANNED) {
            throw new PlanException("Начать можно только запланированный этап");
        }

        if (!expected.getId().equals(targetStep.getId())) {
            throw new OutOfOrderException("Нельзя начать этап «" + targetStep.getTitle() + "». Сначала необходимо выполнить этап «" + expected.getTitle() + "».");
        }
    }

    @Override
    public String getPolicyName() {
        return "Строгая последовательность";
    }
}
