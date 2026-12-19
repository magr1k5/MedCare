package medcare.domain.exception;

/** Возникает, когда запрошенного пациента нет в картотеке. */
public class PatientNotFoundException extends RuntimeException {
    private static final long serialVersionUID = 1L;
    public PatientNotFoundException(String message) {
        super(message);
    }
}
