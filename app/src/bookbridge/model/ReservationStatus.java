package bookbridge.model;

/** Lifecycle of a reservation. Allowed changes: WAITING -> FULFILLED, or WAITING -> CANCELLED. */
public enum ReservationStatus {
    WAITING, FULFILLED, CANCELLED
}
