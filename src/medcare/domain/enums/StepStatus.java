package medcare.domain.enums;

import java.util.Map;
import java.util.Set;

/** Состояние этапа плана лечения. Допустимые переходы централизованы здесь. */
public enum StepStatus {
    PLANNED("Запланирован"),
    IN_PROGRESS("Выполняется"),
    COMPLETED("Завершён");

    private static final Map<StepStatus, Set<StepStatus>> ALLOWED_TRANSITIONS = Map.of(
            PLANNED, Set.of(IN_PROGRESS),
            IN_PROGRESS, Set.of(COMPLETED),
            COMPLETED, Set.of()
    );

    private final String displayName;

    StepStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public boolean canTransitionTo(StepStatus next) {
        return next != null && ALLOWED_TRANSITIONS.get(this).contains(next);
    }
}
