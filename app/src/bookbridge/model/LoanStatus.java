package bookbridge.model;

/** Lifecycle of an issued loan. Allowed change: ACTIVE -> RETURNED (once). */
public enum LoanStatus {
    ACTIVE, RETURNED
}
