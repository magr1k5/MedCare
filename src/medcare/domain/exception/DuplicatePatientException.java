package medcare.domain.exception;

/** Ошибка регистрации пациента, который уже есть в картотеке. */
public class DuplicatePatientException extends RuntimeException {
    private static final long serialVersionUID = 1L;
    public DuplicatePatientException(String message) {
        super(message);
    }
}
