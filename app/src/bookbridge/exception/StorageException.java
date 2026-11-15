package bookbridge.exception;

/**
 * The database could not be reached, or it refused an action. This is an unchecked exception
 * (the repository methods have no "throws" clause), and the main window turns it into a friendly
 * message. The message never contains the password.
 */
public class StorageException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public StorageException(String message) {
        super(message);
    }

    public StorageException(String message, Throwable cause) {
        super(message, cause);
    }
}
