package bookbridge.repository;

import bookbridge.model.Book;
import bookbridge.model.Loan;
import bookbridge.model.LoanStatus;
import bookbridge.model.Member;
import bookbridge.model.Reservation;
import bookbridge.model.ReservationStatus;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Keeps everything in Maps while the program runs (nothing survives a restart).
 * Maps give fast lookup by ID/ISBN; LinkedHashMap keeps insertion order, which is also ID order.
 * Used for the service-layer tests. The JDBC version replaces it later.
 */
public final class InMemoryLibraryRepository implements LibraryRepository {
    private final Map<String, Member> members = new LinkedHashMap<>();
    private final Map<String, Book> books = new LinkedHashMap<>();
    private final Map<Long, Loan> loans = new LinkedHashMap<>();
    private final Map<Long, Reservation> reservations = new LinkedHashMap<>();
    private long nextLoanId = 1;
    private long nextReservationId = 1;

    @Override public void saveMember(Member member) { members.put(member.getMemberId(), member); }
    @Override public Optional<Member> findMember(String memberId) { return Optional.ofNullable(members.get(memberId)); }
    @Override public List<Member> findAllMembers() { return new ArrayList<>(members.values()); }

    @Override public void saveBook(Book book) { books.put(book.getIsbn(), book); }
    @Override public Optional<Book> findBook(String isbn) { return Optional.ofNullable(books.get(isbn)); }
    @Override public List<Book> findAllBooks() { return new ArrayList<>(books.values()); }

    @Override
    public Loan saveLoan(Loan loan) {
        if (loan.getLoanId() == 0) loan.assignId(nextLoanId++);
        loans.put(loan.getLoanId(), loan);
        return loan;
    }
    @Override public Optional<Loan> findLoan(long loanId) { return Optional.ofNullable(loans.get(loanId)); }
    @Override public List<Loan> findAllLoans() { return new ArrayList<>(loans.values()); }

    @Override
    public List<Loan> findActiveLoansByMember(String memberId) {
        return loans.values().stream()
                .filter(l -> l.getStatus() == LoanStatus.ACTIVE)
                .filter(l -> l.getMember().getMemberId().equals(memberId))
                .collect(Collectors.toList());
    }

    @Override
    public Reservation saveReservation(Reservation reservation) {
        if (reservation.getReservationId() == 0) reservation.assignId(nextReservationId++);
        reservations.put(reservation.getReservationId(), reservation);
        return reservation;
    }
    @Override public Optional<Reservation> findReservation(long id) { return Optional.ofNullable(reservations.get(id)); }
    @Override public List<Reservation> findAllReservations() { return new ArrayList<>(reservations.values()); }

    @Override
    public List<Reservation> findWaitingReservations(String isbn) {
        return reservations.values().stream()
                .filter(r -> r.getStatus() == ReservationStatus.WAITING)
                .filter(r -> r.getBook().getIsbn().equals(isbn))
                .sorted((a, b) -> Long.compare(a.getReservationId(), b.getReservationId()))
                .collect(Collectors.toList());
    }
}
