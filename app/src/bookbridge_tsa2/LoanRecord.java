package bookbridge_tsa2;

/** One borrowing transaction, including its outcome and projected late-return charge. */
public final class LoanRecord {
    public static final int MIN_REQUESTED_DAYS = 1;
    public static final int MAX_REQUESTED_DAYS = 30;

    private static int nextLoanNumber = 1;

    private final int loanNumber;
    private final Member member;
    private final LibraryBook book;
    private final int requestedDays;
    private final int lateDays;
    private final LoanOutcome outcome;
    private final Reservation reservation;
    private final double estimatedLateCharge;

    public LoanRecord(Member member, LibraryBook book, int requestedDays, int lateDays) {
        if (member == null) throw new IllegalArgumentException("Member is required.");
        if (book == null) throw new IllegalArgumentException("Book is required.");
        if (requestedDays < MIN_REQUESTED_DAYS || requestedDays > MAX_REQUESTED_DAYS) {
            throw new IllegalArgumentException("Requested days must be from 1 to 30.");
        }
        if (lateDays < 0) throw new IllegalArgumentException("Late days cannot be negative.");

        this.loanNumber = nextLoanNumber++;
        this.member = member;
        this.book = book;
        this.requestedDays = requestedDays;
        this.lateDays = lateDays;

        if (!book.isAvailable()) {
            this.outcome = LoanOutcome.RESERVED;
            this.reservation = new Reservation(member, book);
        } else if (requestedDays <= member.getMaximumLoanDays()) {
            this.outcome = LoanOutcome.APPROVED;
            this.reservation = null;
        } else {
            this.outcome = LoanOutcome.DENIED;
            this.reservation = null;
        }
        // TSA1 estimates the charge from late days and the member's daily rate for every request.
        this.estimatedLateCharge = lateDays * member.getDailyFine();
    }

    public int getLoanNumber() { return loanNumber; }
    public Member getMember() { return member; }
    public LibraryBook getBook() { return book; }
    public int getRequestedDays() { return requestedDays; }
    public int getLateDays() { return lateDays; }
    public LoanOutcome getOutcome() { return outcome; }
    public Reservation getReservation() { return reservation; }
    public double getEstimatedLateCharge() { return estimatedLateCharge; }

    @Override public String toString() {
        return "Loan #" + loanNumber + " - " + member.getMemberName() + " / "
                + book.getTitle() + " / " + outcome + " / PHP "
                + String.format(java.util.Locale.ROOT, "%.2f", estimatedLateCharge);
    }
}
