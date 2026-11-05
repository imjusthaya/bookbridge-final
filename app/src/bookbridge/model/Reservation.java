package bookbridge.model;

import bookbridge.exception.RuleViolationException;
import bookbridge.exception.ValidationException;

/**
 * A place in the waiting line for a book. Queue order is the order of reservation IDs (first in, first out).
 * Allowed changes: WAITING -> FULFILLED or WAITING -> CANCELLED. Nothing else.
 */
public final class Reservation implements Notifiable {
    private long reservationId;          // 0 until the repository assigns it
    private final Member member;
    private final Book book;
    private ReservationStatus status = ReservationStatus.WAITING;

    public Reservation(Member member, Book book) throws ValidationException {
        if (member == null) throw new ValidationException("Member is required.");
        if (book == null) throw new ValidationException("Book is required.");
        this.member = member;
        this.book = book;
    }

    /** Called once by the repository when the reservation is first stored. */
    public void assignId(long id) {
        if (reservationId != 0) throw new IllegalStateException("Reservation ID is already assigned.");
        reservationId = id;
    }

    public void fulfill() throws RuleViolationException {
        requireWaiting("fulfilled");
        status = ReservationStatus.FULFILLED;
    }

    public void cancel() throws RuleViolationException {
        requireWaiting("cancelled");
        status = ReservationStatus.CANCELLED;
    }

    private void requireWaiting(String action) throws RuleViolationException {
        if (status != ReservationStatus.WAITING) {
            throw new RuleViolationException("Reservation #" + reservationId + " is " + status
                    + " and cannot be " + action + ".");
        }
    }

    public long getReservationId() { return reservationId; }
    public Member getMember() { return member; }
    public Book getBook() { return book; }
    public ReservationStatus getStatus() { return status; }

    @Override
    public String getNotificationMessage() {
        return "Reservation #" + reservationId + " created for " + book.getTitle()
                + "; member " + member.getMemberName() + " will be notified when it is available.";
    }
}
