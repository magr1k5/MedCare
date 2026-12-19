package medcare.domain.policy;

import medcare.domain.model.PlanStep;
import medcare.domain.model.TreatmentPlan;

/** Strategy: задаёт правило, по которому разрешается начинать этапы лечения. */
public interface SequencePolicy {
    boolean canStart(TreatmentPlan plan, PlanStep targetStep);

    void validateCanStart(TreatmentPlan plan, PlanStep targetStep);

    String getPolicyName();
}
