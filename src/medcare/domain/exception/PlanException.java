package medcare.domain.exception;

/** Базовая ошибка бизнес-правил плана лечения. */
public class PlanException extends RuntimeException {
    private static final long serialVersionUID = 1L;
    public PlanException(String message) {
        super(message);
    }
}
