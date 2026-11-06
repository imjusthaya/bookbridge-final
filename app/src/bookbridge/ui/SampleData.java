package bookbridge.ui;

import bookbridge.exception.LibraryException;
import bookbridge.service.BookSort;
import bookbridge.service.LibraryService;

/** A few records so testers can try the screens quickly. Only loads into an EMPTY library. */
final class SampleData {
    private SampleData() { }

    /** Returns a short message saying what happened. */
    static String load(LibraryService service) throws LibraryException {
        if (!service.searchMembers("").isEmpty() || !service.searchBooks("", false, BookSort.TITLE).isEmpty()) {
            return "Sample data was NOT loaded: it can only be added to an empty library.";
        }
        service.addMember("STUDENT", "S-001", "Ana Cruz");
        service.addMember("STUDENT", "S-002", "David Lim");
        service.addMember("FACULTY", "F-001", "Dr. Ben Santos");
        service.addMember("GUEST", "G-001", "Carla Reyes");
        service.addBook("978-0001", "Java Fundamentals", 2);
        service.addBook("978-0002", "Data Structures", 1);
        service.addBook("978-0003", "Operating Systems", 3);
        service.addBook("978-0004", "Discrete Mathematics", 1);
        return "Sample data loaded: 4 members and 4 books. Tip: borrow \"Data Structures\" (1 copy) twice "
                + "to see a reservation.";
    }
}
