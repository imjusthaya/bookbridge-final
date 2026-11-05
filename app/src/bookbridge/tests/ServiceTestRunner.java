package bookbridge.tests;

import bookbridge.exception.DuplicateException;
import bookbridge.exception.NotFoundException;
import bookbridge.exception.RuleViolationException;
import bookbridge.exception.ValidationException;
import bookbridge.model.Book;
import bookbridge.model.FacultyMember;
import bookbridge.model.GuestMember;
import bookbridge.model.Loan;
import bookbridge.model.LoanOutcome;
import bookbridge.model.LoanStatus;
import bookbridge.model.Member;
import bookbridge.model.Reservation;
import bookbridge.model.ReservationStatus;
import bookbridge.model.StudentMember;
import bookbridge.repository.InMemoryLibraryRepository;
import bookbridge.service.BookSort;
import bookbridge.service.CirculationReport;
import bookbridge.service.LibraryService;
import bookbridge.service.LoanResult;
import bookbridge.service.QueueResult;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

/**
 * Dependency-free tests for the BookBridge service layer (no JUnit needed).
 * Each test builds its own empty library, so tests cannot affect each other.
 * Run this file in NetBeans: right-click ServiceTestRunner.java > Run File.
 */
public final class ServiceTestRunner {
    private static final LocalDate DAY = LocalDate.of(2026, 11, 10);
    private static int passed;
    private static int failed;

    private ServiceTestRunner() { }

    /** A test body that may throw any exception. */
    private interface Body { void run() throws Exception; }

    public static void main(String[] args) {
        // --- TSA1/TSA2 rules carried over to the new service ---
        run("REG-1 normal student approval (10 days, limit 14)", ServiceTestRunner::normalStudentApproval);
        run("REG-2 unavailable book creates a reservation", ServiceTestRunner::unavailableReservation);
        run("REG-3 guest over limit (10 > 7 days) is denied, nothing stored", ServiceTestRunner::guestDenied);
        run("REG-4 exact student limit (14 days) approved, 15 denied", ServiceTestRunner::studentBoundary);
        run("REG-5 availability is checked BEFORE the day limit", ServiceTestRunner::availabilityBeforeDayLimit);
        run("POLY-1 Member[] returns each subtype's policy", ServiceTestRunner::memberArrayPolicies);
        // --- validation ---
        run("VAL-1 blank member ID/name, blank ISBN/title, bad type rejected", ServiceTestRunner::blankFieldsRejected);
        run("VAL-2 requested days 0 and 31 rejected; 1 and 30 accepted", ServiceTestRunner::daysBoundaries);
        run("VAL-3 book needs at least 1 copy", ServiceTestRunner::copiesMinimum);
        run("VAL-4 duplicate member ID and duplicate ISBN rejected", ServiceTestRunner::duplicatesRejected);
        run("VAL-5 unknown member / book / loan / reservation -> not found", ServiceTestRunner::notFoundCases);
        // --- return and fees ---
        run("RET-1 on-time return: fee 0, copy back on shelf", ServiceTestRunner::onTimeReturn);
        run("RET-2 late fee: student 3 days late = PHP 15", ServiceTestRunner::studentLateFee);
        run("RET-3 late fee: faculty 2 days = PHP 4, guest 1 day = PHP 10", ServiceTestRunner::facultyAndGuestLateFee);
        run("RET-4 returning twice is rejected and changes nothing", ServiceTestRunner::returnTwiceRejected);
        run("RET-5 return date before issue date rejected", ServiceTestRunner::returnBeforeIssueRejected);
        // --- loan count limit ---
        run("LIM-1 4th active loan denied (tentative limit 3); returning frees a slot", ServiceTestRunner::activeLoanLimit);
        run("LIM-2 same member cannot borrow or queue the same book twice", ServiceTestRunner::duplicateRequestsRejected);
        // --- reservations and queue ---
        run("Q-1 queue is first-in first-out across two returns", ServiceTestRunner::queueFifo);
        run("Q-2 new request joins the line when others are waiting", ServiceTestRunner::queueFairness);
        run("Q-3 empty queue and no-free-copy give a message, not an error", ServiceTestRunner::queueEmptyAndNoCopy);
        run("Q-4 queue blocked when next member is at the loan limit", ServiceTestRunner::queueBlockedByLimit);
        run("Q-5 cancelled reservation is skipped; second cancel rejected", ServiceTestRunner::cancelReservation);
        // --- catalog, search, reports ---
        run("CAT-1 update book: cannot go below copies on loan; raising adds copies", ServiceTestRunner::updateBook);
        run("SRCH-1 search, availability filter and sorting", ServiceTestRunner::searchFilterSort);
        run("RPT-1 circulation report numbers match the data", ServiceTestRunner::circulationReport);
        run("SEC-1 quotes and SQL-like text are stored as plain data", ServiceTestRunner::quoteLikeText);

        System.out.println("\nTest results: " + passed + " passed, " + failed + " failed.");
        if (failed > 0) System.exit(1);
    }

    // ================================================================== tests

    private static void normalStudentApproval() throws Exception {
        LibraryService s = newService();
        s.addMember("STUDENT", "M001", "Ana Cruz");
        s.addBook("978-1", "Java Fundamentals", 1);
        LoanResult r = s.requestLoan("M001", "978-1", 10, DAY);
        check(r.getOutcome() == LoanOutcome.APPROVED, "expected APPROVED");
        check(r.getLoan().getDueDate().equals(DAY.plusDays(10)), "due date should be issue date + 10");
        check(r.getLoan().getLoanId() == 1, "first loan should get ID 1");
        check(!s.searchBooks("978-1", false, null).get(0).isAvailable(), "the only copy should now be out");
    }

    private static void unavailableReservation() throws Exception {
        LibraryService s = newService();
        s.addMember("STUDENT", "M001", "Ana Cruz");
        s.addMember("FACULTY", "M002", "Ben Santos");
        s.addBook("978-2", "Computer Architecture", 1);
        s.requestLoan("M001", "978-2", 5, DAY);
        LoanResult r = s.requestLoan("M002", "978-2", 20, DAY);
        check(r.getOutcome() == LoanOutcome.RESERVED, "expected RESERVED");
        check(r.getReservation() != null && r.getReservation().getReservationId() == 1, "reservation #1 expected");
        check(r.getReservation().getNotificationMessage().contains("Computer Architecture"), "message should name the book");
        check(r.getLoan() == null, "no loan is issued for a reservation");
    }

    private static void guestDenied() throws Exception {
        LibraryService s = newService();
        s.addMember("GUEST", "M003", "Carla Reyes");
        s.addBook("978-3", "Discrete Mathematics", 1);
        LoanResult r = s.requestLoan("M003", "978-3", 10, DAY);
        check(r.getOutcome() == LoanOutcome.DENIED, "10 days exceeds the guest limit of 7");
        check(s.listLoans(null).isEmpty(), "a denied request must not create a loan");
        check(s.searchBooks("", false, null).get(0).isAvailable(), "the copy must stay on the shelf");
    }

    private static void studentBoundary() throws Exception {
        LibraryService s = newService();
        s.addMember("STUDENT", "M004", "David Lim");
        s.addBook("978-4", "Data Structures", 2);
        check(s.requestLoan("M004", "978-4", 14, DAY).getOutcome() == LoanOutcome.APPROVED, "14 days must be approved");
        s.addMember("STUDENT", "M005", "Eve Tan");
        check(s.requestLoan("M005", "978-4", 15, DAY).getOutcome() == LoanOutcome.DENIED, "15 days must be denied");
    }

    private static void availabilityBeforeDayLimit() throws Exception {
        LibraryService s = newService();
        s.addMember("GUEST", "G1", "Guest One");
        s.addMember("STUDENT", "S1", "Student One");
        s.addBook("978-5", "Operating Systems", 1);
        s.requestLoan("S1", "978-5", 5, DAY);
        LoanResult r = s.requestLoan("G1", "978-5", 25, DAY); // 25 days is over the guest limit
        check(r.getOutcome() == LoanOutcome.RESERVED, "unavailable book is RESERVED even if days exceed the limit");
    }

    private static void memberArrayPolicies() throws Exception {
        Member[] members = { new StudentMember("S", "Student"), new FacultyMember("F", "Faculty"),
                             new GuestMember("G", "Guest") };
        int[] days = {14, 30, 7};
        double[] fines = {5.0, 2.0, 10.0};
        for (int i = 0; i < members.length; i++) {
            check(members[i].getMaximumLoanDays() == days[i], "loan days wrong for " + members[i].getMembershipType());
            checkMoney(members[i].getDailyFine(), fines[i]);
        }
    }

    private static void blankFieldsRejected() throws Exception {
        LibraryService s = newService();
        expect(ValidationException.class, () -> s.addMember("STUDENT", "  ", "Name"));
        expect(ValidationException.class, () -> s.addMember("STUDENT", "M1", ""));
        expect(ValidationException.class, () -> s.addMember("TEACHER", "M1", "Name"));
        expect(ValidationException.class, () -> s.addMember(null, "M1", "Name"));
        expect(ValidationException.class, () -> s.addBook("", "Title", 1));
        expect(ValidationException.class, () -> s.addBook("978-9", "   ", 1));
        check(s.searchMembers("").isEmpty() && s.searchBooks("", false, null).isEmpty(), "nothing should be stored");
    }

    private static void daysBoundaries() throws Exception {
        LibraryService s = newService();
        s.addMember("FACULTY", "F1", "Faculty One");
        s.addMember("GUEST", "G1", "Guest One");
        s.addBook("A", "Book A", 1);
        s.addBook("B", "Book B", 1);
        expect(ValidationException.class, () -> s.requestLoan("F1", "A", 0, DAY));
        expect(ValidationException.class, () -> s.requestLoan("F1", "A", 31, DAY));
        expect(ValidationException.class, () -> s.requestLoan("F1", "A", -5, DAY));
        check(s.requestLoan("F1", "A", 30, DAY).getOutcome() == LoanOutcome.APPROVED, "30 days (faculty) approved");
        check(s.requestLoan("G1", "B", 1, DAY).getOutcome() == LoanOutcome.APPROVED, "1 day (guest) approved");
    }

    private static void copiesMinimum() throws Exception {
        LibraryService s = newService();
        expect(ValidationException.class, () -> s.addBook("X", "Title", 0));
        expect(ValidationException.class, () -> s.addBook("X", "Title", -1));
    }

    private static void duplicatesRejected() throws Exception {
        LibraryService s = newService();
        s.addMember("STUDENT", "M1", "Ana");
        s.addBook("I1", "Title", 1);
        expect(DuplicateException.class, () -> s.addMember("GUEST", "M1", "Someone Else"));
        expect(DuplicateException.class, () -> s.addBook("I1", "Another Title", 3));
        check(s.searchMembers("").size() == 1 && s.searchBooks("", false, null).size() == 1, "no extra records");
    }

    private static void notFoundCases() throws Exception {
        LibraryService s = newService();
        s.addMember("STUDENT", "M1", "Ana");
        s.addBook("I1", "Title", 1);
        expect(NotFoundException.class, () -> s.requestLoan("NOPE", "I1", 5, DAY));
        expect(NotFoundException.class, () -> s.requestLoan("M1", "NOPE", 5, DAY));
        expect(NotFoundException.class, () -> s.returnBook(99, DAY));
        expect(NotFoundException.class, () -> s.cancelReservation(99));
        expect(NotFoundException.class, () -> s.processQueue("NOPE", DAY));
        expect(NotFoundException.class, () -> s.renameMember("NOPE", "X"));
        expect(NotFoundException.class, () -> s.updateBook("NOPE", "X", 1));
    }

    private static void onTimeReturn() throws Exception {
        LibraryService s = newService();
        s.addMember("STUDENT", "M1", "Ana");
        s.addBook("I1", "Title", 1);
        Loan loan = s.requestLoan("M1", "I1", 10, DAY).getLoan();
        Loan returned = s.returnBook(loan.getLoanId(), DAY.plusDays(10)); // exactly on the due date
        check(returned.getStatus() == LoanStatus.RETURNED, "status should be RETURNED");
        check(returned.getLateDays() == 0, "returning on the due date is not late");
        checkMoney(returned.getFee(), 0.0);
        check(s.searchBooks("", false, null).get(0).isAvailable(), "copy must be back on the shelf");
    }

    private static void studentLateFee() throws Exception {
        LibraryService s = newService();
        s.addMember("STUDENT", "M1", "Ana");
        s.addBook("I1", "Title", 1);
        Loan loan = s.requestLoan("M1", "I1", 10, DAY).getLoan();
        Loan returned = s.returnBook(loan.getLoanId(), DAY.plusDays(13));
        check(returned.getLateDays() == 3, "3 days late expected");
        checkMoney(returned.getFee(), 15.0);
    }

    private static void facultyAndGuestLateFee() throws Exception {
        LibraryService s = newService();
        s.addMember("FACULTY", "F1", "Ben");
        s.addMember("GUEST", "G1", "Carla");
        s.addBook("A", "Book A", 1);
        s.addBook("B", "Book B", 1);
        Loan f = s.requestLoan("F1", "A", 20, DAY).getLoan();
        Loan g = s.requestLoan("G1", "B", 7, DAY).getLoan();
        checkMoney(s.returnBook(f.getLoanId(), DAY.plusDays(22)).getFee(), 4.0);
        checkMoney(s.returnBook(g.getLoanId(), DAY.plusDays(8)).getFee(), 10.0);
    }

    private static void returnTwiceRejected() throws Exception {
        LibraryService s = newService();
        s.addMember("STUDENT", "M1", "Ana");
        s.addBook("I1", "Title", 2);
        Loan loan = s.requestLoan("M1", "I1", 5, DAY).getLoan();
        s.returnBook(loan.getLoanId(), DAY.plusDays(1));
        expect(RuleViolationException.class, () -> s.returnBook(loan.getLoanId(), DAY.plusDays(2)));
        check(s.searchBooks("", false, null).get(0).getAvailableCopies() == 2, "copies must not exceed total");
    }

    private static void returnBeforeIssueRejected() throws Exception {
        LibraryService s = newService();
        s.addMember("STUDENT", "M1", "Ana");
        s.addBook("I1", "Title", 1);
        Loan loan = s.requestLoan("M1", "I1", 5, DAY).getLoan();
        expect(ValidationException.class, () -> s.returnBook(loan.getLoanId(), DAY.minusDays(1)));
        check(loan.getStatus() == LoanStatus.ACTIVE, "loan must stay ACTIVE after a rejected return");
    }

    private static void activeLoanLimit() throws Exception {
        LibraryService s = newService();
        s.addMember("FACULTY", "F1", "Ben");
        for (int i = 1; i <= 4; i++) s.addBook("B" + i, "Book " + i, 1);
        Loan first = s.requestLoan("F1", "B1", 5, DAY).getLoan();
        check(s.requestLoan("F1", "B2", 5, DAY).getOutcome() == LoanOutcome.APPROVED, "2nd approved");
        check(s.requestLoan("F1", "B3", 5, DAY).getOutcome() == LoanOutcome.APPROVED, "3rd approved");
        LoanResult fourth = s.requestLoan("F1", "B4", 5, DAY);
        check(fourth.getOutcome() == LoanOutcome.DENIED, "4th must be denied at the limit of "
                + LibraryService.MAX_ACTIVE_LOANS);
        check(s.listLoans(LoanStatus.ACTIVE).size() == 3, "still 3 active loans");
        s.returnBook(first.getLoanId(), DAY.plusDays(1));
        check(s.requestLoan("F1", "B4", 5, DAY.plusDays(1)).getOutcome() == LoanOutcome.APPROVED,
                "approved again after a return");
    }

    private static void duplicateRequestsRejected() throws Exception {
        LibraryService s = newService();
        s.addMember("STUDENT", "M1", "Ana");
        s.addMember("STUDENT", "M2", "Ben");
        s.addBook("I1", "Title", 1);
        s.requestLoan("M1", "I1", 5, DAY);
        expect(DuplicateException.class, () -> s.requestLoan("M1", "I1", 5, DAY)); // already holds it
        s.requestLoan("M2", "I1", 5, DAY);                                          // M2 joins the queue
        expect(DuplicateException.class, () -> s.requestLoan("M2", "I1", 5, DAY)); // already waiting
        check(s.listReservations(ReservationStatus.WAITING).size() == 1, "only one reservation");
    }

    private static void queueFifo() throws Exception {
        LibraryService s = newService();
        for (String id : new String[] {"M1", "M2", "M3"}) s.addMember("STUDENT", id, "Member " + id);
        s.addBook("I1", "Title", 1);
        Loan l1 = s.requestLoan("M1", "I1", 5, DAY).getLoan();
        s.requestLoan("M2", "I1", 5, DAY);   // reservation 1
        s.requestLoan("M3", "I1", 5, DAY);   // reservation 2
        s.returnBook(l1.getLoanId(), DAY.plusDays(2));

        QueueResult first = s.processQueue("I1", DAY.plusDays(2));
        check(first.isProcessed(), "first call should serve someone");
        check(first.getLoan().getMember().getMemberId().equals("M2"), "M2 reserved first, so M2 is served first");
        check(first.getReservation().getStatus() == ReservationStatus.FULFILLED, "reservation becomes FULFILLED");
        check(first.getLoan().getRequestedDays() == StudentMember.MAXIMUM_LOAN_DAYS, "student gets the 14-day maximum");

        s.returnBook(first.getLoan().getLoanId(), DAY.plusDays(5));
        QueueResult second = s.processQueue("I1", DAY.plusDays(5));
        check(second.isProcessed() && second.getLoan().getMember().getMemberId().equals("M3"), "M3 is served next");
        check(s.listReservations(ReservationStatus.WAITING).isEmpty(), "queue is now empty");
    }

    private static void queueFairness() throws Exception {
        LibraryService s = newService();
        for (String id : new String[] {"M1", "M2", "M3"}) s.addMember("STUDENT", id, "Member " + id);
        s.addBook("I1", "Title", 1);
        Loan l1 = s.requestLoan("M1", "I1", 5, DAY).getLoan();
        s.requestLoan("M2", "I1", 5, DAY);              // M2 waits
        s.returnBook(l1.getLoanId(), DAY.plusDays(1));  // copy is on the shelf, but M2 is first in line
        LoanResult m3 = s.requestLoan("M3", "I1", 5, DAY.plusDays(1));
        check(m3.getOutcome() == LoanOutcome.RESERVED, "M3 must not jump ahead of M2");
        check(s.listLoans(LoanStatus.ACTIVE).isEmpty(), "no active loan: the copy is held for the queue");
    }

    private static void queueEmptyAndNoCopy() throws Exception {
        LibraryService s = newService();
        s.addMember("STUDENT", "M1", "Ana");
        s.addMember("STUDENT", "M2", "Ben");
        s.addBook("I1", "Title", 1);
        QueueResult none = s.processQueue("I1", DAY);
        check(!none.isProcessed() && none.getMessage().contains("Nobody"), "empty queue message expected");
        s.requestLoan("M1", "I1", 5, DAY);
        s.requestLoan("M2", "I1", 5, DAY);               // waits, no copy free
        QueueResult noCopy = s.processQueue("I1", DAY);
        check(!noCopy.isProcessed() && noCopy.getMessage().contains("available"), "no-copy message expected");
        check(s.listReservations(ReservationStatus.WAITING).size() == 1, "reservation untouched");
    }

    private static void queueBlockedByLimit() throws Exception {
        LibraryService s = newService();
        s.addMember("FACULTY", "F1", "Ben");
        s.addMember("STUDENT", "S1", "Ana");
        s.addBook("A", "Book A", 1);
        s.addBook("B", "Book B", 1);
        s.addBook("C", "Book C", 1);
        s.addBook("D", "Book D", 1);
        Loan dLoan = s.requestLoan("S1", "D", 5, DAY).getLoan();   // S1 holds D
        s.requestLoan("F1", "A", 5, DAY);
        s.requestLoan("F1", "B", 5, DAY);
        s.requestLoan("F1", "C", 5, DAY);                          // F1 now at the limit
        LoanResult wait = s.requestLoan("F1", "D", 5, DAY);        // D unavailable -> F1 queues
        check(wait.getOutcome() == LoanOutcome.RESERVED, "F1 queues for D");
        s.returnBook(dLoan.getLoanId(), DAY.plusDays(1));
        QueueResult r = s.processQueue("D", DAY.plusDays(1));
        check(!r.isProcessed() && r.getMessage().contains("limit"), "blocked by the loan limit");
        check(s.listReservations(ReservationStatus.WAITING).size() == 1, "reservation stays WAITING");
    }

    private static void cancelReservation() throws Exception {
        LibraryService s = newService();
        for (String id : new String[] {"M1", "M2", "M3"}) s.addMember("STUDENT", id, "Member " + id);
        s.addBook("I1", "Title", 1);
        Loan l1 = s.requestLoan("M1", "I1", 5, DAY).getLoan();
        Reservation r2 = s.requestLoan("M2", "I1", 5, DAY).getReservation();
        s.requestLoan("M3", "I1", 5, DAY);
        Reservation cancelled = s.cancelReservation(r2.getReservationId());
        check(cancelled.getStatus() == ReservationStatus.CANCELLED, "status CANCELLED");
        expect(RuleViolationException.class, () -> s.cancelReservation(r2.getReservationId()));
        s.returnBook(l1.getLoanId(), DAY.plusDays(1));
        QueueResult served = s.processQueue("I1", DAY.plusDays(1));
        check(served.getLoan().getMember().getMemberId().equals("M3"), "cancelled M2 is skipped, M3 is served");
    }

    private static void updateBook() throws Exception {
        LibraryService s = newService();
        s.addMember("STUDENT", "M1", "Ana");
        s.addMember("STUDENT", "M2", "Ben");
        s.addBook("I1", "Old Title", 3);
        s.requestLoan("M1", "I1", 5, DAY);
        s.requestLoan("M2", "I1", 5, DAY);                    // 2 copies out, 1 on the shelf
        expect(RuleViolationException.class, () -> s.updateBook("I1", "New Title", 1)); // 1 < 2 out
        expect(ValidationException.class, () -> s.updateBook("I1", "New Title", 0));
        check(s.searchBooks("I1", false, null).get(0).getTotalCopies() == 3, "failed updates change nothing");
        Book b = s.updateBook("I1", "New Title", 5);
        check(b.getTotalCopies() == 5 && b.getAvailableCopies() == 3, "total 5 with 2 out = 3 available");
        check(b.getTitle().equals("New Title"), "title updated");
        expect(ValidationException.class, () -> s.updateBook("I1", "  ", 5));
    }

    private static void searchFilterSort() throws Exception {
        LibraryService s = newService();
        s.addMember("STUDENT", "M1", "Ana");
        s.addBook("111", "Java Fundamentals", 2);
        s.addBook("222", "Algorithms", 1);
        s.addBook("333", "zebra care", 3);
        check(s.searchBooks("JAVA", false, null).size() == 1, "search is case-insensitive");
        check(s.searchBooks("222", false, null).get(0).getTitle().equals("Algorithms"), "search by ISBN");
        check(s.searchBooks("nothing", false, null).isEmpty(), "no match gives an empty list");
        List<Book> byTitle = s.searchBooks("", false, BookSort.TITLE);
        check(byTitle.get(0).getTitle().equals("Algorithms") && byTitle.get(2).getTitle().equals("zebra care"),
                "TITLE sort ignores upper/lower case");
        check(s.searchBooks("", false, BookSort.ISBN).get(0).getIsbn().equals("111"), "ISBN sort");
        s.requestLoan("M1", "222", 5, DAY);                    // Algorithms now has 0 copies
        List<Book> onShelf = s.searchBooks("", true, BookSort.MOST_AVAILABLE);
        check(onShelf.size() == 2, "available-only hides Algorithms");
        check(onShelf.get(0).getIsbn().equals("333"), "MOST_AVAILABLE puts 3 copies first");
        check(s.searchMembers("an").size() == 1 && s.searchMembers("zzz").isEmpty(), "member search");
    }

    private static void circulationReport() throws Exception {
        LibraryService s = newService();
        s.addMember("STUDENT", "S1", "Ana");
        s.addMember("FACULTY", "F1", "Ben");
        s.addMember("GUEST", "G1", "Carla");
        s.addBook("A", "Book A", 2);
        s.addBook("B", "Book B", 1);
        Loan a = s.requestLoan("S1", "A", 5, DAY).getLoan();       // returned late below
        s.requestLoan("F1", "A", 10, DAY);                          // active, overdue by report date
        s.requestLoan("G1", "B", 7, DAY);                           // active, not overdue
        s.requestLoan("S1", "B", 5, DAY);                           // reservation (waiting)
        s.returnBook(a.getLoanId(), DAY.plusDays(7));               // 2 days late = PHP 10
        CirculationReport r = s.getReport(DAY.plusDays(12));        // F1 due day 10 -> overdue; G1 due day 7 -> overdue
        check(r.getTotalTitles() == 2 && r.getTotalCopies() == 3, "2 titles, 3 copies");
        check(r.getAvailableCopies() == 1, "A has 1 on the shelf after the return, B has 0");
        check(r.getActiveLoans() == 2 && r.getReturnedLoans() == 1, "2 active, 1 returned");
        check(r.getOverdueLoans() == 2, "both active loans are overdue on day +12");
        check(r.getWaitingReservations() == 1, "1 waiting reservation");
        checkMoney(r.getTotalFeesCharged(), 10.0);
        check(r.getActiveLoansByMembershipType().get("FACULTY") == 1
                && r.getActiveLoansByMembershipType().get("GUEST") == 1, "active loans by type");
        check(s.getReport(DAY.plusDays(8)).getOverdueLoans() == 1, "on day +8 only the guest loan is overdue");
    }

    private static void quoteLikeText() throws Exception {
        LibraryService s = newService();
        String name = "O'Brien \"Bob\"; DROP TABLE members;--";
        String title = "It's a \"Test\"; SELECT * FROM books;";
        s.addMember("STUDENT", "M'1", name);
        s.addBook("I'1", title, 1);
        check(s.searchMembers("drop table").get(0).getMemberName().equals(name), "name kept exactly");
        check(s.searchBooks("select *", false, null).get(0).getTitle().equals(title), "title kept exactly");
        check(s.requestLoan("M'1", "I'1", 5, DAY).getOutcome() == LoanOutcome.APPROVED, "still works with quotes");
    }

    // ================================================================== helpers

    private static LibraryService newService() {
        return new LibraryService(new InMemoryLibraryRepository());
    }

    private static void run(String name, Body test) {
        try {
            test.run();
            passed++;
            System.out.println("PASS: " + name);
        } catch (Throwable ex) {
            failed++;
            System.out.println("FAIL: " + name + " - " + ex);
        }
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    private static void checkMoney(double actual, double expected) {
        if (Math.abs(actual - expected) > 0.0001) {
            throw new AssertionError(String.format(Locale.ROOT, "expected %.2f but got %.2f", expected, actual));
        }
    }

    /** Passes only if the body throws the given exception type. */
    private static void expect(Class<? extends Throwable> type, Body body) {
        try {
            body.run();
        } catch (Throwable ex) {
            if (type.isInstance(ex)) return;
            throw new AssertionError("expected " + type.getSimpleName() + " but got " + ex);
        }
        throw new AssertionError("expected " + type.getSimpleName() + " but nothing was thrown");
    }
}
