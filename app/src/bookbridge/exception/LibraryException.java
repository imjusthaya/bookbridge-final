package bookbridge.exception;

/**
 * Base class for every expected BookBridge problem (bad input, missing record, broken rule).
 * It is a checked exception, so callers such as the future Swing screens must handle it
 * and can show its message to the user.
 */
public class LibraryException extends Exception {
    private static final long serialVersionUID = 1L;

    public LibraryException(String message) {
        super(message);
    }
}
