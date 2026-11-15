package bookbridge.repository;

import bookbridge.exception.LibraryException;
import bookbridge.model.Book;
import bookbridge.model.Loan;
import bookbridge.model.Member;
import bookbridge.model.Reservation;
import java.util.List;
import java.util.Optional;

/**
 * Storage contract for the whole library. The service layer only talks to this interface.
 * Today it is implemented in memory; later a JDBC class will implement the same methods
 * and the service rules will not change.
 *
 * Every save method stores a NEW object or UPDATES an existing one. After changing an
 * object (for example taking a copy from a book), the service must call the matching save method.
 */
public interface LibraryRepository {

    void saveMember(Member member);
    Optional<Member> findMember(String memberId);
    List<Member> findAllMembers();

    void saveBook(Book book);
    Optional<Book> findBook(String isbn);
    List<Book> findAllBooks();

    /** Stores the loan. A new loan (ID 0) receives its ID here. Returns the same loan. */
    Loan saveLoan(Loan loan);
    Optional<Loan> findLoan(long loanId);
    List<Loan> findAllLoans();
    List<Loan> findActiveLoansByMember(String memberId);

    /** Stores the reservation. A new reservation (ID 0) receives its ID here. Returns the same reservation. */
    Reservation saveReservation(Reservation reservation);
    Optional<Reservation> findReservation(long reservationId);
    List<Reservation> findAllReservations();

    /** Waiting reservations for one book, oldest first (queue order). */
    List<Reservation> findWaitingReservations(String isbn);

    /** Work that must succeed or fail as ONE unit (for example: take a copy AND store the loan). */
    @FunctionalInterface
    interface Work<T> {
        T run() throws LibraryException;
    }

    /**
     * Runs the work as one transaction. A database version commits when the work finishes normally
     * and rolls EVERYTHING back if it throws, so a half-finished change is never stored.
     * The in-memory version has nothing to undo, so it simply runs the work.
     */
    default <T> T inTransaction(Work<T> work) throws LibraryException {
        return work.run();
    }
}
