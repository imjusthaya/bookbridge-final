package bookbridge.exception;

/** Input is missing or out of range (blank text, days outside 1-30, unknown membership type). */
public class ValidationException extends LibraryException {
    private static final long serialVersionUID = 1L;

    public ValidationException(String message) {
        super(message);
    }
}
