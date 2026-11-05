package bookbridge.exception;

/** The action is not allowed in the current state (returning twice, cancelling twice, no copies left). */
public class RuleViolationException extends LibraryException {
    private static final long serialVersionUID = 1L;

    public RuleViolationException(String message) {
        super(message);
    }
}
