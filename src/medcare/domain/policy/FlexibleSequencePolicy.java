package medcare.domain.policy;

import medcare.domain.enums.StepStatus;
import medcare.domain.exception.PlanException;
import medcare.domain.model.PlanStep;
import medcare.domain.model.TreatmentPlan;

/** Позволяет выбрать любой запланированный этап, но не допускает параллельного выполнения. */
public class FlexibleSequencePolicy implements SequencePolicy {

    @Override
    public boolean canStart(TreatmentPlan plan, PlanStep targetStep) {
        return !plan.hasStepInProgress() && targetStep.getStatus() == StepStatus.PLANNED;
    }

    @Override
    public void validateCanStart(TreatmentPlan plan, PlanStep targetStep) {
        if (plan.hasStepInProgress()) {
            throw new PlanException("Сначала завершите текущий этап лечения");
        }
        if (targetStep.getStatus() != StepStatus.PLANNED) {
            throw new PlanException("Начать можно только запланированный этап");
        }
    }

    @Override
    public String getPolicyName() {
        return "Гибкая последовательность";
    }
}
