package medcare.domain.exception;

/** Возникает, когда пользователь пытается нарушить строгую последовательность этапов. */
public class OutOfOrderException extends PlanException {
    private static final long serialVersionUID = 1L;
    public OutOfOrderException(String message) {
        super(message);
    }
}
