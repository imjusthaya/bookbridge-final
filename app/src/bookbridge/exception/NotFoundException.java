package bookbridge.exception;

/** A member, book, loan or reservation that was asked for does not exist. */
public class NotFoundException extends LibraryException {
    private static final long serialVersionUID = 1L;

    public NotFoundException(String message) {
        super(message);
    }
}
