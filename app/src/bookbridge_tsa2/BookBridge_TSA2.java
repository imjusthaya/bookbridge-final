package bookbridge_tsa2;

import java.util.Locale;
import java.util.Scanner;

/** Console application layer. Input/output remains outside the domain classes. */
public final class BookBridge_TSA2 {
    private BookBridge_TSA2() { }

    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);
        LibraryService library = new LibraryService();
        System.out.println("=================================");
        System.out.println("BOOKBRIDGE TSA2 - LIBRARY INTAKE");
        System.out.println("=================================");

        for (int i = 0; i < LibraryService.REQUIRED_TRANSACTIONS; i++) {
            System.out.println("\n=================================");
            System.out.println("BOOKBRIDGE - REQUEST " + (i + 1));
            System.out.println("=================================");

            String memberId = readRequiredText(input, "Member ID: ", "Invalid: Member ID cannot be blank.");
            String memberName = readRequiredText(input, "Member Name: ", "Invalid: Member Name cannot be blank.");
            String membershipType = readMembershipType(input);
            String isbn = readRequiredText(input, "ISBN: ", "Invalid: ISBN cannot be blank.");
            String title = readRequiredText(input, "Book Title: ", "Invalid: Book Title cannot be blank.");
            int requestedDays = readIntegerInRange(input, "Requested Loan Days (1-30): ", 1, 30,
                    "Invalid: Requested days must be from 1 to 30.");
            boolean available = readAvailability(input);
            int lateDays = readNonnegativeInteger(input, "Late Days: ");

            Member member = createMember(membershipType, memberId, memberName);
            LibraryBook book = new LibraryBook(isbn, title, available);
            LoanRecord record = library.processLoan(member, book, requestedDays, lateDays);
            printRecord(record);
        }

        printSummary(library.getSummary());
        input.close();
    }

    private static String readRequiredText(Scanner input, String prompt, String error) {
        while (true) {
            System.out.print(prompt);
            String value = input.nextLine().trim();
            if (!value.isEmpty()) return value;
            System.out.println(error);
        }
    }

    private static String readMembershipType(Scanner input) {
        while (true) {
            System.out.print("Membership Type (STUDENT/FACULTY/GUEST): ");
            String type = input.nextLine().trim().toUpperCase(Locale.ROOT);
            if (type.equals("STUDENT") || type.equals("FACULTY") || type.equals("GUEST")) return type;
            System.out.println("Invalid membership type.");
        }
    }

    private static int readIntegerInRange(Scanner input, String prompt, int min, int max, String rangeError) {
        while (true) {
            System.out.print(prompt);
            String value = input.nextLine().trim();
            try {
                int number = Integer.parseInt(value);
                if (number >= min && number <= max) return number;
                System.out.println(rangeError);
            } catch (NumberFormatException ex) {
                System.out.println("Invalid: Enter a whole number.");
            }
        }
    }

    private static int readNonnegativeInteger(Scanner input, String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = input.nextLine().trim();
            try {
                int number = Integer.parseInt(value);
                if (number >= 0) return number;
                System.out.println("Invalid: Late days cannot be negative.");
            } catch (NumberFormatException ex) {
                System.out.println("Invalid: Enter a whole number.");
            }
        }
    }

    private static boolean readAvailability(Scanner input) {
        while (true) {
            System.out.print("Is the book available? (Y/N): ");
            String value = input.nextLine().trim().toUpperCase(Locale.ROOT);
            if (value.equals("Y")) return true;
            if (value.equals("N")) return false;
            System.out.println("Invalid: Enter Y or N.");
        }
    }

    private static Member createMember(String type, String id, String name) {
        switch (type) {
            case "STUDENT": return new StudentMember(id, name);
            case "FACULTY": return new FacultyMember(id, name);
            case "GUEST": return new GuestMember(id, name);
            default: throw new IllegalArgumentException("Unsupported membership type: " + type);
        }
    }

    private static void printRecord(LoanRecord record) {
        System.out.println("\n--- REQUEST RESULT ---");
        System.out.println("Loan Number: " + record.getLoanNumber());
        System.out.println("Member: " + record.getMember().getMemberName());
        System.out.println("Book: " + record.getBook().getTitle());
        System.out.println("Membership: " + record.getMember().getMembershipType());
        System.out.println("Outcome: " + record.getOutcome());
        System.out.printf(Locale.ROOT, "Estimated Late Charge: PHP %.2f%n", record.getEstimatedLateCharge());
        if (record.getReservation() != null) {
            System.out.println(record.getReservation().getNotificationMessage());
        }
    }

    private static void printSummary(OperationalSummary summary) {
        LoanRecord greatest = summary.getGreatestRequestedDaysRecord();
        System.out.println("\n=================================");
        System.out.println("BOOKBRIDGE OPERATIONAL SUMMARY");
        System.out.println("=================================");
        System.out.println("Approved Requests: " + summary.getApprovedCount());
        System.out.println("Reserved Requests: " + summary.getReservedCount());
        System.out.println("Denied Requests: " + summary.getDeniedCount());
        System.out.println("\nRequest with Greatest Requested Days:");
        System.out.println("Member: " + greatest.getMember().getMemberName());
        System.out.println("Book: " + greatest.getBook().getTitle());
        System.out.println("Requested Days: " + greatest.getRequestedDays());
        System.out.printf(Locale.ROOT, "\nTotal Estimated Late Charge: PHP %.2f%n",
                summary.getTotalEstimatedLateCharge());
    }
}
