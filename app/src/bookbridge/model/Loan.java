package bookbridge.model;

import bookbridge.exception.RuleViolationException;
import bookbridge.exception.ValidationException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * One issued loan. It starts ACTIVE and becomes RETURNED exactly once.
 * The late charge is worked out at return time: late days x the member's daily fine.
 */
public final class Loan {
    public static final int MIN_REQUESTED_DAYS = 1;
    public static final int MAX_REQUESTED_DAYS = 30;

    private long loanId;                 // 0 until the repository assigns it
    private final Member member;
    private final Book book;
    private final int requestedDays;
    private final LocalDate issueDate;
    private final LocalDate dueDate;
    private LocalDate returnDate;        // null until returned
    private LoanStatus status = LoanStatus.ACTIVE;
    private int lateDays;
    private double fee;

    public Loan(Member member, Book book, int requestedDays, LocalDate issueDate) throws ValidationException {
        if (member == null) throw new ValidationException("Member is required.");
        if (book == null) throw new ValidationException("Book is required.");
        if (issueDate == null) throw new ValidationException("Issue date is required.");
        Validator.requireRange(requestedDays, MIN_REQUESTED_DAYS, MAX_REQUESTED_DAYS,
                "Requested days must be from 1 to 30.");
        this.member = member;
        this.book = book;
        this.requestedDays = requestedDays;
        this.issueDate = issueDate;
        this.dueDate = issueDate.plusDays(requestedDays);
    }

    /** Called once by the repository when the loan is first stored. */
    public void assignId(long id) {
        if (loanId != 0) throw new IllegalStateException("Loan ID is already assigned.");
        loanId = id;
    }

    /** Completes the loan. Late days = days after the due date (never negative). */
    public void markReturned(LocalDate returned) throws ValidationException, RuleViolationException {
        if (status == LoanStatus.RETURNED) {
            throw new RuleViolationException("Loan #" + loanId + " was already returned.");
        }
        if (returned == null) throw new ValidationException("Return date is required.");
        if (returned.isBefore(issueDate)) {
            throw new ValidationException("Return date cannot be before the issue date.");
        }
        this.returnDate = returned;
        this.lateDays = (int) Math.max(0, ChronoUnit.DAYS.between(dueDate, returned));
        this.fee = lateDays * member.getDailyFine();
        this.status = LoanStatus.RETURNED;
    }

    public boolean isOverdue(LocalDate asOf) {
        return status == LoanStatus.ACTIVE && asOf.isAfter(dueDate);
    }

    public long getLoanId() { return loanId; }
    public Member getMember() { return member; }
    public Book getBook() { return book; }
    public int getRequestedDays() { return requestedDays; }
    public LocalDate getIssueDate() { return issueDate; }
    public LocalDate getDueDate() { return dueDate; }
    public LocalDate getReturnDate() { return returnDate; }
    public LoanStatus getStatus() { return status; }
    public int getLateDays() { return lateDays; }
    public double getFee() { return fee; }

    @Override public String toString() {
        return "Loan #" + loanId + " - " + member.getMemberName() + " / " + book.getTitle()
                + " / " + status + " / due " + dueDate;
    }
}
