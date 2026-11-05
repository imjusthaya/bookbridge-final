package bookbridge.model;

import bookbridge.exception.ValidationException;

/** Small shared checks used by the model and service classes. */
public final class Validator {
    private Validator() { }

    /** Returns the trimmed text, or throws if it is null or blank. */
    public static String requireText(String value, String fieldName) throws ValidationException {
        if (value == null || value.trim().isEmpty()) {
            throw new ValidationException(fieldName + " cannot be blank.");
        }
        return value.trim();
    }

    /** Returns the value if it is between min and max (inclusive), or throws with the given message. */
    public static int requireRange(int value, int min, int max, String message) throws ValidationException {
        if (value < min || value > max) {
            throw new ValidationException(message);
        }
        return value;
    }
}
