package bookbridge.service;

import bookbridge.model.Loan;
import bookbridge.model.LoanOutcome;
import bookbridge.model.Reservation;

/** Answer to "may this member borrow this book?": what was decided and what was created. */
public final class LoanResult {
    private final LoanOutcome outcome;
    private final Loan loan;                 // only for APPROVED
    private final Reservation reservation;   // only for RESERVED
    private final String message;

    private LoanResult(LoanOutcome outcome, Loan loan, Reservation reservation, String message) {
        this.outcome = outcome;
        this.loan = loan;
        this.reservation = reservation;
        this.message = message;
    }

    static LoanResult approved(Loan loan) {
        return new LoanResult(LoanOutcome.APPROVED, loan, null,
                "Approved. Loan #" + loan.getLoanId() + " is due " + loan.getDueDate() + ".");
    }

    static LoanResult reserved(Reservation reservation, String reason) {
        return new LoanResult(LoanOutcome.RESERVED, null, reservation,
                reason + " " + reservation.getNotificationMessage());
    }

    static LoanResult denied(String reason) {
        return new LoanResult(LoanOutcome.DENIED, null, null, "Denied. " + reason);
    }

    public LoanOutcome getOutcome() { return outcome; }
    public Loan getLoan() { return loan; }
    public Reservation getReservation() { return reservation; }
    public String getMessage() { return message; }
}
