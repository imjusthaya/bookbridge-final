package bookbridge_tsa2;

import java.util.Locale;

/** Dependency-free test runner for five TSA1 regression cases and two polymorphism cases. */
public final class TSA2TestRunner {
    private static int passed;
    private static int failed;

    private TSA2TestRunner() { }

    public static void main(String[] args) {
        run("TSA1 Test 1 - normal student approval and PHP 10 fine", TSA2TestRunner::testNormalApproval);
        run("TSA1 Test 2 - unavailable book creates reservation", TSA2TestRunner::testUnavailableReservation);
        run("TSA1 Test 3 - guest over-limit denial and PHP 30 fine", TSA2TestRunner::testGuestDenial);
        run("TSA1 Test 4 - exact student limit is approved", TSA2TestRunner::testBoundaryApproval);
        run("TSA1 Test 5 - summary totals are preserved", TSA2TestRunner::testSummary);
        run("Polymorphism Test 1 - Member[] dispatches subtype policy", TSA2TestRunner::testMemberArrayDispatch);
        run("Polymorphism Test 2 - common Member reference drives loan rules", TSA2TestRunner::testCommonReferenceDispatch);
        System.out.println("\nTest results: " + passed + " passed, " + failed + " failed.");
        if (failed > 0) System.exit(1);
    }

    private static void run(String name, Runnable test) {
        try {
            test.run();
            passed++;
            System.out.println("PASS: " + name);
        } catch (Throwable ex) {
            failed++;
            System.out.println("FAIL: " + name + " - " + ex.getMessage());
        }
    }

    private static void testNormalApproval() {
        LoanRecord record = loan(new StudentMember("M001", "Ana Cruz"), "9780000000001",
                "Java Fundamentals", 10, true, 2);
        check(record.getOutcome() == LoanOutcome.APPROVED, "expected APPROVED");
        checkMoney(record.getEstimatedLateCharge(), 10.0);
    }

    private static void testUnavailableReservation() {
        LoanRecord record = loan(new FacultyMember("M002", "Ben Santos"), "9780000000002",
                "Computer Architecture", 20, false, 0);
        check(record.getOutcome() == LoanOutcome.RESERVED, "expected RESERVED");
        check(record.getReservation() != null, "reservation object should be created");
        checkMoney(record.getEstimatedLateCharge(), 0.0);
    }

    private static void testGuestDenial() {
        LoanRecord record = loan(new GuestMember("M003", "Carla Reyes"), "9780000000003",
                "Discrete Mathematics", 10, true, 3);
        check(record.getOutcome() == LoanOutcome.DENIED, "10 days exceeds guest limit of 7");
        checkMoney(record.getEstimatedLateCharge(), 30.0);
    }

    private static void testBoundaryApproval() {
        LoanRecord record = loan(new StudentMember("M004", "David Lim"), "9780000000004",
                "Data Structures", 14, true, 1);
        check(record.getOutcome() == LoanOutcome.APPROVED, "14 days equals student limit and must be approved");
        checkMoney(record.getEstimatedLateCharge(), 5.0);
    }

    private static void testSummary() {
        LibraryService service = new LibraryService();
        service.processLoan(new StudentMember("M001", "Ana Cruz"), new LibraryBook("9780000000001", "Java Fundamentals", true), 10, 2);
        service.processLoan(new FacultyMember("M002", "Ben Santos"), new LibraryBook("9780000000002", "Computer Architecture", false), 20, 0);
        service.processLoan(new GuestMember("M003", "Carla Reyes"), new LibraryBook("9780000000003", "Discrete Mathematics", true), 10, 3);
        service.processLoan(new StudentMember("M004", "David Lim"), new LibraryBook("9780000000004", "Data Structures", true), 14, 1);
        service.processLoan(new FacultyMember("M005", "Ella Garcia"), new LibraryBook("9780000000005", "Database Systems", true), 30, 4);
        OperationalSummary summary = service.getSummary();
        check(summary.getApprovedCount() == 3, "expected 3 approved");
        check(summary.getReservedCount() == 1, "expected 1 reserved");
        check(summary.getDeniedCount() == 1, "expected 1 denied");
        check(summary.getGreatestRequestedDaysRecord().getRequestedDays() == 30, "expected greatest requested days 30");
        check("Ella Garcia".equals(summary.getGreatestRequestedDaysRecord().getMember().getMemberName()), "expected Ella Garcia at maximum");
        checkMoney(summary.getTotalEstimatedLateCharge(), 53.0);
    }

    private static void testMemberArrayDispatch() {
        Member[] members = {
            new StudentMember("S", "Student"),
            new FacultyMember("F", "Faculty"),
            new GuestMember("G", "Guest")
        };
        int[] expectedDays = {14, 30, 7};
        double[] expectedFines = {5.0, 2.0, 10.0};
        for (int i = 0; i < members.length; i++) {
            check(members[i].getMaximumLoanDays() == expectedDays[i], "maximum loan policy mismatch for " + members[i].getMembershipType());
            checkMoney(members[i].getDailyFine(), expectedFines[i]);
        }
    }

    private static void testCommonReferenceDispatch() {
        Member student = new StudentMember("S2", "Student Reference");
        Member guest = new GuestMember("G2", "Guest Reference");
        LoanRecord studentLoan = loan(student, "9780000000011", "Book A", 10, true, 2);
        LoanRecord guestLoan = loan(guest, "9780000000012", "Book B", 10, true, 2);
        check(studentLoan.getOutcome() == LoanOutcome.APPROVED, "student reference should use 14-day policy");
        checkMoney(studentLoan.getEstimatedLateCharge(), 10.0);
        check(guestLoan.getOutcome() == LoanOutcome.DENIED, "guest reference should use 7-day policy");
        checkMoney(guestLoan.getEstimatedLateCharge(), 20.0);
    }

    private static LoanRecord loan(Member member, String isbn, String title, int days, boolean available, int lateDays) {
        return new LoanRecord(member, new LibraryBook(isbn, title, available), days, lateDays);
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    private static void checkMoney(double actual, double expected) {
        if (Math.abs(actual - expected) > 0.0001) {
            throw new AssertionError(String.format(Locale.ROOT, "expected %.2f but got %.2f", expected, actual));
        }
    }
}
