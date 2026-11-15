package bookbridge.service;

import bookbridge.exception.DuplicateException;
import bookbridge.exception.LibraryException;
import bookbridge.exception.NotFoundException;
import bookbridge.exception.RuleViolationException;
import bookbridge.exception.ValidationException;
import bookbridge.model.Book;
import bookbridge.model.Loan;
import bookbridge.model.LoanStatus;
import bookbridge.model.Member;
import bookbridge.model.Reservation;
import bookbridge.model.ReservationStatus;
import bookbridge.model.Validator;
import bookbridge.repository.LibraryRepository;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * All BookBridge business rules live here. Screens and tests call this class;
 * it talks to storage only through LibraryRepository (no SQL, no Swing).
 *
 * Loan decision order (kept from TSA1/TSA2):
 *   1. book not on the shelf            -> RESERVED
 *   2. requested days over the limit    -> DENIED
 *   3. NEW: member already has MAX_ACTIVE_LOANS -> DENIED
 *   4. otherwise                        -> APPROVED (loan issued)
 * Extra rule: if other people are already waiting for the book, a new request joins the line
 * (RESERVED) even if a copy is on the shelf, so the queue stays first-in first-out.
 */
public final class LibraryService {
    public static final int MIN_REQUESTED_DAYS = Loan.MIN_REQUESTED_DAYS;
    public static final int MAX_REQUESTED_DAYS = Loan.MAX_REQUESTED_DAYS;

    /** TENTATIVE VALUE: the approved limit on simultaneous active loans has not been confirmed. */
    public static final int MAX_ACTIVE_LOANS = 3;

    private final LibraryRepository repository;

    public LibraryService(LibraryRepository repository) {
        if (repository == null) throw new IllegalArgumentException("Repository is required.");
        this.repository = repository;
    }

    // ------------------------------------------------------------------ members

    public Member addMember(String type, String memberId, String name) throws LibraryException {
        Member member = Member.create(type, memberId, name);
        if (repository.findMember(member.getMemberId()).isPresent()) {
            throw new DuplicateException("Member ID " + member.getMemberId() + " already exists.");
        }
        repository.saveMember(member);
        return member;
    }

    public Member renameMember(String memberId, String newName) throws LibraryException {
        Member member = requireMember(memberId);
        member.rename(newName);
        repository.saveMember(member);
        return member;
    }

    /** Members whose ID or name contains the keyword (blank keyword = everyone), sorted by name. */
    public List<Member> searchMembers(String keyword) {
        String key = normalize(keyword);
        return repository.findAllMembers().stream()
                .filter(m -> key.isEmpty()
                        || m.getMemberId().toLowerCase(Locale.ROOT).contains(key)
                        || m.getMemberName().toLowerCase(Locale.ROOT).contains(key))
                .sorted(Comparator.comparing((Member m) -> m.getMemberName().toLowerCase(Locale.ROOT)))
                .collect(Collectors.toList());
    }

    // ------------------------------------------------------------------ catalog

    public Book addBook(String isbn, String title, int copies) throws LibraryException {
        Book book = Book.newBook(isbn, title, copies);
        if (repository.findBook(book.getIsbn()).isPresent()) {
            throw new DuplicateException("ISBN " + book.getIsbn() + " already exists.");
        }
        repository.saveBook(book);
        return book;
    }

    public Book updateBook(String isbn, String newTitle, int newTotalCopies) throws LibraryException {
        Book book = requireBook(isbn);
        book.changeDetails(newTitle, newTotalCopies);
        repository.saveBook(book);
        return book;
    }

    /** Books whose title or ISBN contains the keyword, optionally only those on the shelf, sorted. */
    public List<Book> searchBooks(String keyword, boolean availableOnly, BookSort sort) {
        String key = normalize(keyword);
        BookSort order = (sort == null) ? BookSort.TITLE : sort;
        return repository.findAllBooks().stream()
                .filter(b -> key.isEmpty()
                        || b.getTitle().toLowerCase(Locale.ROOT).contains(key)
                        || b.getIsbn().toLowerCase(Locale.ROOT).contains(key))
                .filter(b -> !availableOnly || b.isAvailable())
                .sorted(order.comparator())
                .collect(Collectors.toList());
    }

    // ------------------------------------------------------------------ circulation

    /** Decides a loan request and, if approved, issues the loan. See the class comment for the order. */
    public LoanResult requestLoan(String memberId, String isbn, int requestedDays, LocalDate today)
            throws LibraryException {
        // Everything inside is one transaction: the copy taken from the book and the new loan are stored together.
        return repository.inTransaction(() -> decideLoan(memberId, isbn, requestedDays, today));
    }

    private LoanResult decideLoan(String memberId, String isbn, int requestedDays, LocalDate today)
            throws LibraryException {
        Validator.requireRange(requestedDays, MIN_REQUESTED_DAYS, MAX_REQUESTED_DAYS,
                "Requested days must be from 1 to 30.");
        requireDate(today, "Date");
        Member member = requireMember(memberId);
        Book book = requireBook(isbn);

        if (repository.findActiveLoansByMember(member.getMemberId()).stream()
                .anyMatch(l -> l.getBook().getIsbn().equals(book.getIsbn()))) {
            throw new DuplicateException(member.getMemberName() + " already has \"" + book.getTitle() + "\" on loan.");
        }
        List<Reservation> waiting = repository.findWaitingReservations(book.getIsbn());
        if (waiting.stream().anyMatch(r -> r.getMember().getMemberId().equals(member.getMemberId()))) {
            throw new DuplicateException(member.getMemberName() + " is already waiting for \"" + book.getTitle() + "\".");
        }

        // Rule 1: not on the shelf (or others are queued first) -> RESERVED
        if (!book.isAvailable() || !waiting.isEmpty()) {
            Reservation reservation = repository.saveReservation(new Reservation(member, book));
            String reason = book.isAvailable()
                    ? "Others are already waiting for this book."
                    : "No copy is available.";
            return LoanResult.reserved(reservation, reason);
        }
        // Rule 2: more days than the membership allows -> DENIED
        if (requestedDays > member.getMaximumLoanDays()) {
            return LoanResult.denied(member.getMembershipType() + " members may borrow for at most "
                    + member.getMaximumLoanDays() + " days.");
        }
        // Rule 3: too many active loans -> DENIED
        if (repository.findActiveLoansByMember(member.getMemberId()).size() >= MAX_ACTIVE_LOANS) {
            return LoanResult.denied(member.getMemberName() + " already has " + MAX_ACTIVE_LOANS
                    + " active loans, which is the limit.");
        }
        // Rule 4: approved
        book.takeCopy();
        Loan loan = new Loan(member, book, requestedDays, today);
        repository.saveBook(book);
        repository.saveLoan(loan);
        return LoanResult.approved(loan);
    }

    /** Returns a loan: sets the return date, late days and fee, and puts the copy back on the shelf. */
    public Loan returnBook(long loanId, LocalDate returnDate) throws LibraryException {
        return repository.inTransaction(() -> completeReturn(loanId, returnDate));
    }

    private Loan completeReturn(long loanId, LocalDate returnDate) throws LibraryException {
        requireDate(returnDate, "Return date");
        Loan loan = repository.findLoan(loanId)
                .orElseThrow(() -> new NotFoundException("Loan #" + loanId + " was not found."));
        if (loan.getStatus() == LoanStatus.RETURNED) {
            throw new RuleViolationException("Loan #" + loanId + " was already returned.");
        }
        if (returnDate.isBefore(loan.getIssueDate())) {
            throw new ValidationException("Return date cannot be before the issue date.");
        }
        // Read the book again (locked in the database) so the copy count is current.
        Book book = requireBook(loan.getBook().getIsbn());
        book.returnCopy();
        loan.markReturned(returnDate);
        repository.saveBook(book);
        repository.saveLoan(loan);
        return loan;
    }

    /**
     * Serves the oldest waiting reservation for a book: issues a loan for that member's maximum
     * loan days (assumption). If nobody is waiting, no copy is free, or the member is at the
     * active-loan limit, nothing changes and a message explains why.
     */
    public QueueResult processQueue(String isbn, LocalDate today) throws LibraryException {
        return repository.inTransaction(() -> serveQueue(isbn, today));
    }

    private QueueResult serveQueue(String isbn, LocalDate today) throws LibraryException {
        requireDate(today, "Date");
        Book book = requireBook(isbn);
        List<Reservation> waiting = repository.findWaitingReservations(book.getIsbn());
        if (waiting.isEmpty()) {
            return QueueResult.notProcessed("Nobody is waiting for \"" + book.getTitle() + "\".");
        }
        if (!book.isAvailable()) {
            return QueueResult.notProcessed("No copy of \"" + book.getTitle() + "\" is available yet.");
        }
        Reservation next = waiting.get(0);
        Member member = next.getMember();
        if (repository.findActiveLoansByMember(member.getMemberId()).size() >= MAX_ACTIVE_LOANS) {
            return QueueResult.notProcessed(member.getMemberName() + " has reached the limit of "
                    + MAX_ACTIVE_LOANS + " active loans, so the queue was left unchanged.");
        }
        next.fulfill();
        book.takeCopy();
        Loan loan = new Loan(member, book, member.getMaximumLoanDays(), today);
        repository.saveReservation(next);
        repository.saveBook(book);
        repository.saveLoan(loan);
        return QueueResult.processed(next, loan);
    }

    public Reservation cancelReservation(long reservationId) throws LibraryException {
        Reservation reservation = repository.findReservation(reservationId)
                .orElseThrow(() -> new NotFoundException("Reservation #" + reservationId + " was not found."));
        reservation.cancel();
        repository.saveReservation(reservation);
        return reservation;
    }

    // ------------------------------------------------------------------ lists and reports

    /** Loans with the given status, or all loans if status is null. Oldest first. */
    public List<Loan> listLoans(LoanStatus status) {
        return repository.findAllLoans().stream()
                .filter(l -> status == null || l.getStatus() == status)
                .sorted(Comparator.comparingLong(Loan::getLoanId))
                .collect(Collectors.toList());
    }

    /** Reservations with the given status, or all if status is null. Oldest first. */
    public List<Reservation> listReservations(ReservationStatus status) {
        return repository.findAllReservations().stream()
                .filter(r -> status == null || r.getStatus() == status)
                .sorted(Comparator.comparingLong(Reservation::getReservationId))
                .collect(Collectors.toList());
    }

    public CirculationReport getReport(LocalDate asOf) throws LibraryException {
        requireDate(asOf, "Report date");
        List<Book> books = repository.findAllBooks();
        List<Loan> loans = repository.findAllLoans();
        List<Loan> active = new ArrayList<>();
        int returned = 0;
        double fees = 0.0;
        for (Loan loan : loans) {
            if (loan.getStatus() == LoanStatus.ACTIVE) {
                active.add(loan);
            } else {
                returned++;
                fees += loan.getFee();
            }
        }
        int overdue = (int) active.stream().filter(l -> l.isOverdue(asOf)).count();
        Map<String, Integer> byType = new TreeMap<>();
        for (Loan loan : active) {
            byType.merge(loan.getMember().getMembershipType(), 1, Integer::sum);
        }
        int waiting = (int) repository.findAllReservations().stream()
                .filter(r -> r.getStatus() == ReservationStatus.WAITING).count();
        return new CirculationReport(
                books.size(),
                books.stream().mapToInt(Book::getTotalCopies).sum(),
                books.stream().mapToInt(Book::getAvailableCopies).sum(),
                active.size(), overdue, returned, waiting, fees, byType);
    }

    // ------------------------------------------------------------------ helpers

    private Member requireMember(String memberId) throws LibraryException {
        String id = Validator.requireText(memberId, "Member ID");
        return repository.findMember(id)
                .orElseThrow(() -> new NotFoundException("Member " + id + " was not found."));
    }

    private Book requireBook(String isbn) throws LibraryException {
        String clean = Validator.requireText(isbn, "ISBN");
        return repository.findBook(clean)
                .orElseThrow(() -> new NotFoundException("Book with ISBN " + clean + " was not found."));
    }

    private static void requireDate(LocalDate date, String fieldName) throws ValidationException {
        if (date == null) throw new ValidationException(fieldName + " is required.");
    }

    private static String normalize(String keyword) {
        return keyword == null ? "" : keyword.trim().toLowerCase(Locale.ROOT);
    }
}
