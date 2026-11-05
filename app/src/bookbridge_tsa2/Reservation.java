package bookbridge_tsa2;

/** A reservation created when a requested book is not currently available. */
public final class Reservation implements Notifiable {
    private static int nextReservationNumber = 1;

    private final int reservationNumber;
    private final Member member;
    private final LibraryBook book;

    public Reservation(Member member, LibraryBook book) {
        if (member == null) throw new IllegalArgumentException("Member is required.");
        if (book == null) throw new IllegalArgumentException("Book is required.");
        this.reservationNumber = nextReservationNumber++;
        this.member = member;
        this.book = book;
    }

    public int getReservationNumber() { return reservationNumber; }
    public Member getMember() { return member; }
    public LibraryBook getBook() { return book; }

    @Override
    public String getNotificationMessage() {
        return "Reservation #" + reservationNumber + " created for " + book.getTitle()
                + "; member " + member.getMemberName() + " will be notified when it is available.";
    }
}
