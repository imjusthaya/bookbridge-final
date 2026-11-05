package bookbridge.exception;

/** The record (or the same request) already exists. */
public class DuplicateException extends LibraryException {
    private static final long serialVersionUID = 1L;

    public DuplicateException(String message) {
        super(message);
    }
}
