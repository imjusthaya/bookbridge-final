package bookbridge.service;

import bookbridge.model.Loan;
import bookbridge.model.Reservation;

/** Answer to "serve the next person in the waiting line". Not serving anyone is a normal result, not an error. */
public final class QueueResult {
    private final boolean processed;
    private final Reservation reservation;
    private final Loan loan;
    private final String message;

    private QueueResult(boolean processed, Reservation reservation, Loan loan, String message) {
        this.processed = processed;
        this.reservation = reservation;
        this.loan = loan;
        this.message = message;
    }

    static QueueResult processed(Reservation reservation, Loan loan) {
        return new QueueResult(true, reservation, loan, "Reservation #" + reservation.getReservationId()
                + " fulfilled. Loan #" + loan.getLoanId() + " issued to " + loan.getMember().getMemberName()
                + ", due " + loan.getDueDate() + ".");
    }

    static QueueResult notProcessed(String message) {
        return new QueueResult(false, null, null, message);
    }

    public boolean isProcessed() { return processed; }
    public Reservation getReservation() { return reservation; }
    public Loan getLoan() { return loan; }
    public String getMessage() { return message; }
}
