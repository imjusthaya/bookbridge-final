package bookbridge.tests;

import bookbridge.exception.DuplicateException;
import bookbridge.exception.RuleViolationException;
import bookbridge.exception.StorageException;
import bookbridge.exception.ValidationException;
import bookbridge.model.Book;
import bookbridge.model.Loan;
import bookbridge.model.LoanOutcome;
import bookbridge.model.LoanStatus;
import bookbridge.model.Reservation;
import bookbridge.model.ReservationStatus;
import bookbridge.repository.DbConfig;
import bookbridge.repository.JdbcLibraryRepository;
import bookbridge.service.LibraryService;
import bookbridge.service.LoanResult;
import bookbridge.service.QueueResult;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 * Database tests for BookBridge. They run against the REAL MariaDB database named in db.properties.
 * Every record they create has an ID that starts with "ZT-", and all "ZT-" records are deleted before
 * and after the run, so your own data is not touched.
 *
 * Before running: XAMPP MySQL must be running, schema.sql must be imported, db.properties must exist.
 * Run in NetBeans: right-click DbTestRunner.java > Run File. Copy the Output text into the evidence entry.
 * (The "MySQL stopped" test with the real window is manual; see the database test steps.)
 */
public final class DbTestRunner {
    private static final LocalDate DAY = LocalDate.of(2026, 11, 10);
    private static int passed;
    private static int failed;
    private static int skipped;
    private static DbConfig config;

    private DbTestRunner() { }

    private interface Body { void run() throws Exception; }

    /** Thrown when a test cannot run safely on the current data. */
    private static final class Skipped extends RuntimeException {
        private static final long serialVersionUID = 1L;
        Skipped(String why) { super(why); }
    }

    public static void main(String[] args) {
        try {
            config = DbConfig.load();
            new JdbcLibraryRepository(config).checkConnection();
            cleanup();
        } catch (StorageException | SQLException problem) {
            System.out.println("Database tests cannot start: " + problem.getMessage());
            System.out.println("Test results: 0 passed, 1 failed.");
            return;
        }
        try {
            run("DB-1 connection works and both tables can be read", DbTestRunner::connectionWorks);
            run("DB-2 saved member and book are found again by a NEW repository (like a restart)", DbTestRunner::survivesNewRepository);
            run("DB-3 apostrophes, quotes and SQL-like text are stored as plain data", DbTestRunner::specialCharacters);
            run("DB-4 approved loan: loan row and copy count change together", DbTestRunner::approvedLoanPersists);
            run("DB-5 late return: fee 15.00 and copy back on shelf are stored", DbTestRunner::lateReturnPersists);
            run("DB-6 reservation queue stays first-in first-out after reload", DbTestRunner::queueFifoPersists);
            run("DB-7 cancelled reservation stays cancelled after reload", DbTestRunner::cancelPersists);
            run("DB-8 a failed transaction stores nothing (rollback)", DbTestRunner::rollbackStoresNothing);
            run("DB-9 duplicate ISBN and duplicate member ID rejected", DbTestRunner::duplicatesRejected);
            run("DB-10 text longer than the column is rejected with a clear message", DbTestRunner::tooLongRejected);
            run("DB-11 the database itself rejects bad rows (CHECK rules exist)", DbTestRunner::checkRulesExist);
            run("DB-12 unreachable server gives a friendly error and does not hang", DbTestRunner::unreachableServer);
        } finally {
            try {
                cleanup();
            } catch (SQLException | StorageException problem) {
                System.out.println("Warning: could not remove the ZT- test records: " + problem.getMessage());
            }
        }
        System.out.println();
        if (skipped > 0) System.out.println(skipped + " test(s) skipped (see the SKIP lines above).");
        System.out.println("Test results: " + passed + " passed, " + failed + " failed.");
    }

    // ------------------------------------------------------------------ tests

    private static void connectionWorks() {
        new JdbcLibraryRepository(config).checkConnection();
    }

    private static void survivesNewRepository() throws Exception {
        LibraryService first = service();
        first.addMember("STUDENT", "ZT-M1", "ZT Ana Cruz");
        first.addBook("ZT-B1", "ZT Java Fundamentals", 2);
        LibraryService second = service();   // a brand new repository and connections
        check(second.searchMembers("ZT-M1").size() == 1, "member found again");
        List<Book> books = second.searchBooks("ZT-B1", false, null);
        check(books.size() == 1 && books.get(0).getTotalCopies() == 2 && books.get(0).getAvailableCopies() == 2,
                "book found again with 2 copies");
    }

    private static void specialCharacters() throws Exception {
        String title = "ZT O'Reilly's \"Guide\"; DROP TABLE books;--";
        LibraryService service = service();
        service.addMember("GUEST", "ZT-M2", "ZT Dan O'Neil");
        service.addBook("ZT-B2", title, 1);
        List<Book> found = service().searchBooks("ZT-B2", false, null);
        check(found.size() == 1 && found.get(0).getTitle().equals(title), "title stored exactly as typed");
        check(service().searchMembers("ZT-M2").get(0).getMemberName().equals("ZT Dan O'Neil"), "name with apostrophe stored");
        check(!service().searchBooks("", false, null).isEmpty(), "the books table still exists and has rows");
    }

    private static void approvedLoanPersists() throws Exception {
        LibraryService service = service();
        service.addMember("STUDENT", "ZT-M3", "ZT Student");
        service.addBook("ZT-B3", "ZT Data Structures", 2);
        LoanResult result = service.requestLoan("ZT-M3", "ZT-B3", 7, DAY);
        check(result.getOutcome() == LoanOutcome.APPROVED, "loan approved");
        LibraryService reloaded = service();
        Book book = reloaded.searchBooks("ZT-B3", false, null).get(0);
        check(book.getAvailableCopies() == 1, "available copies dropped from 2 to 1");
        List<Loan> loans = reloaded.listLoans(LoanStatus.ACTIVE);
        check(loans.stream().anyMatch(l -> l.getMember().getMemberId().equals("ZT-M3")
                && l.getDueDate().equals(DAY.plusDays(7))), "active loan with due date " + DAY.plusDays(7));
    }

    private static void lateReturnPersists() throws Exception {
        LibraryService service = service();
        service.addMember("STUDENT", "ZT-M4", "ZT Late Student");
        service.addBook("ZT-B4", "ZT Operating Systems", 1);
        Loan loan = service.requestLoan("ZT-M4", "ZT-B4", 7, DAY).getLoan();
        service.returnBook(loan.getLoanId(), DAY.plusDays(10));    // due DAY+7, so 3 days late
        LibraryService reloaded = service();
        Loan stored = reloaded.listLoans(LoanStatus.RETURNED).stream()
                .filter(l -> l.getLoanId() == loan.getLoanId()).findFirst().orElse(null);
        check(stored != null, "returned loan found after reload");
        check(stored.getLateDays() == 3 && Math.abs(stored.getFee() - 15.0) < 0.001, "3 late days and fee PHP 15.00");
        check(reloaded.searchBooks("ZT-B4", false, null).get(0).getAvailableCopies() == 1, "copy is back on the shelf");
        try {
            reloaded.returnBook(loan.getLoanId(), DAY.plusDays(11));
            check(false, "second return should be rejected");
        } catch (RuleViolationException expected) {
            check(true, "second return rejected");
        }
    }

    private static void queueFifoPersists() throws Exception {
        LibraryService service = service();
        service.addMember("STUDENT", "ZT-M5", "ZT First");
        service.addMember("STUDENT", "ZT-M6", "ZT Second");
        service.addMember("STUDENT", "ZT-M7", "ZT Third");
        service.addBook("ZT-B5", "ZT Discrete Mathematics", 1);
        Loan loan = service.requestLoan("ZT-M5", "ZT-B5", 5, DAY).getLoan();
        check(service.requestLoan("ZT-M6", "ZT-B5", 5, DAY).getOutcome() == LoanOutcome.RESERVED, "second member reserved");
        check(service.requestLoan("ZT-M7", "ZT-B5", 5, DAY).getOutcome() == LoanOutcome.RESERVED, "third member reserved");
        service.returnBook(loan.getLoanId(), DAY.plusDays(5));
        QueueResult served = service().processQueue("ZT-B5", DAY.plusDays(5));
        check(served.isProcessed() && served.getLoan().getMember().getMemberId().equals("ZT-M6"), "oldest waiting member (ZT-M6) served first");
        List<Reservation> waiting = service().listReservations(ReservationStatus.WAITING);
        check(waiting.stream().filter(r -> r.getBook().getIsbn().equals("ZT-B5")).count() == 1
                && waiting.stream().anyMatch(r -> r.getMember().getMemberId().equals("ZT-M7")), "ZT-M7 is still waiting");
    }

    private static void cancelPersists() throws Exception {
        LibraryService service = service();
        service.addMember("STUDENT", "ZT-M8", "ZT Holder");
        service.addMember("STUDENT", "ZT-M9", "ZT Waiter");
        service.addBook("ZT-B6", "ZT One Copy", 1);
        service.requestLoan("ZT-M8", "ZT-B6", 3, DAY);
        Reservation waiting = service.requestLoan("ZT-M9", "ZT-B6", 3, DAY).getReservation();
        service.cancelReservation(waiting.getReservationId());
        boolean cancelled = service().listReservations(ReservationStatus.CANCELLED).stream()
                .anyMatch(r -> r.getReservationId() == waiting.getReservationId());
        check(cancelled, "reservation is CANCELLED after reload");
    }

    private static void rollbackStoresNothing() throws Exception {
        JdbcLibraryRepository repository = new JdbcLibraryRepository(config);
        try {
            repository.inTransaction(() -> {
                repository.saveBook(Book.newBook("ZT-B7", "ZT Rolled Back", 1));
                throw new RuleViolationException("simulated failure after the first write");
            });
            check(false, "the transaction should have thrown");
        } catch (RuleViolationException expected) {
            check(!new JdbcLibraryRepository(config).findBook("ZT-B7").isPresent(), "the book written before the failure is NOT stored");
        }
    }

    private static void duplicatesRejected() throws Exception {
        LibraryService service = service();
        service.addMember("STUDENT", "ZT-M10", "ZT Dup");
        service.addBook("ZT-B8", "ZT Dup Book", 1);
        try {
            service.addBook("ZT-B8", "Another title", 1);
            check(false, "duplicate ISBN should be rejected");
        } catch (DuplicateException expected) {
            check(true, "duplicate ISBN rejected");
        }
        try {
            service.addMember("GUEST", "ZT-M10", "ZT Dup Again");
            check(false, "duplicate member ID should be rejected");
        } catch (DuplicateException expected) {
            check(true, "duplicate member ID rejected");
        }
    }

    private static void tooLongRejected() throws Exception {
        LibraryService service = service();
        try {
            service.addMember("STUDENT", "ZT-M11", "N".repeat(101));
            check(false, "a 101-character name should be rejected");
        } catch (ValidationException expected) {
            check(expected.getMessage().contains("too long"), "101-character name rejected: " + expected.getMessage());
        }
        try {
            service.addBook("ZT-B9", "T".repeat(201), 1);
            check(false, "a 201-character title should be rejected");
        } catch (ValidationException expected) {
            check(true, "201-character title rejected");
        }
        check(service().searchMembers("ZT-M11").isEmpty(), "nothing was stored for the rejected member");
    }

    /** Talks to the database directly, to prove the CHECK rules in schema.sql are really installed. */
    private static void checkRulesExist() throws Exception {
        try (Connection c = config.open()) {
            exec(c, "INSERT INTO books (isbn, title, total_copies, available_copies) VALUES ('ZT-B10', 'ZT bad', 1, 5)");
            check(false, "available copies above total copies should be refused by the database "
                    + "(import the corrected schema.sql)");
        } catch (SQLException expected) {
            check(true, "database refused available_copies > total_copies");
        }
        try (Connection c = config.open()) {
            exec(c, "INSERT INTO members (member_id, full_name, member_type) VALUES ('ZT-M12', 'ZT bad', 'ALIEN')");
            check(false, "member type ALIEN should be refused by the database (import the corrected schema.sql)");
        } catch (SQLException expected) {
            check(true, "database refused member_type ALIEN");
        }
    }

    private static void unreachableServer() throws Exception {
        Path file = Files.createTempFile("dbtest", ".properties");
        String previous = System.getProperty("db.config");
        try {
            Files.write(file, ("db.host=localhost\ndb.port=3999\ndb.user=nobody\ndb.password=nothing\ndb.name="
                    + config.databaseName() + "\n").getBytes());
            System.setProperty("db.config", file.toString());
            DbConfig wrong = DbConfig.load();
            long start = System.currentTimeMillis();
            try {
                new LibraryService(new JdbcLibraryRepository(wrong)).searchMembers("");
                check(false, "a StorageException was expected");
            } catch (StorageException expected) {
                check(expected.getMessage().contains("cannot be reached"), "friendly message: " + expected.getMessage());
            }
            check(System.currentTimeMillis() - start < 10000, "failed within 10 seconds");
        } finally {
            if (previous == null) System.clearProperty("db.config"); else System.setProperty("db.config", previous);
            try {
                Files.deleteIfExists(file);
            } catch (IOException ignored) {
                // a temporary file is left behind; harmless
            }
        }
    }

    // ------------------------------------------------------------------ helpers

    private static LibraryService service() {
        return new LibraryService(new JdbcLibraryRepository(config));
    }

    private static void exec(Connection c, String sql) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.executeUpdate();
        }
    }

    /** Removes every ZT- record, children first. */
    private static void cleanup() throws SQLException {
        try (Connection c = config.open()) {
            exec(c, "DELETE FROM reservations WHERE member_id LIKE 'ZT-%' OR isbn LIKE 'ZT-%'");
            exec(c, "DELETE FROM loans WHERE member_id LIKE 'ZT-%' OR isbn LIKE 'ZT-%'");
            exec(c, "DELETE FROM books WHERE isbn LIKE 'ZT-%'");
            exec(c, "DELETE FROM members WHERE member_id LIKE 'ZT-%'");
        }
    }

    private static void check(boolean condition, String what) {
        if (!condition) throw new AssertionError(what);
    }

    private static void run(String name, Body body) {
        try {
            body.run();
            passed++;
            System.out.println("PASS: " + name);
        } catch (Skipped why) {
            skipped++;
            System.out.println("SKIP: " + name + "  ->  " + why.getMessage());
        } catch (Throwable problem) {
            failed++;
            System.out.println("FAIL: " + name + "  ->  " + problem);
        }
    }
}
