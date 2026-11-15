package bookbridge.model;

import bookbridge.exception.LibraryException;
import bookbridge.exception.RuleViolationException;
import bookbridge.exception.ValidationException;

/**
 * A catalogued title with a copy count. The book is "available" while at least one copy is on the shelf.
 * (TSA2 only had a true/false availability flag; the count lets a title have several copies.)
 */
public final class Book {
    /** Longest ISBN and title the database columns can store. */
    public static final int MAX_ISBN_LENGTH = 20;
    public static final int MAX_TITLE_LENGTH = 200;

    private final String isbn;
    private String title;
    private int totalCopies;
    private int availableCopies;

    public Book(String isbn, String title, int totalCopies, int availableCopies) throws ValidationException {
        this.isbn = Validator.requireText(isbn, "ISBN", MAX_ISBN_LENGTH);
        this.title = Validator.requireText(title, "Book title", MAX_TITLE_LENGTH);
        if (totalCopies < 1) throw new ValidationException("A book must have at least 1 copy.");
        if (availableCopies < 0 || availableCopies > totalCopies) {
            throw new ValidationException("Available copies must be from 0 to the total number of copies.");
        }
        this.totalCopies = totalCopies;
        this.availableCopies = availableCopies;
    }

    /** A new title where every copy starts on the shelf. */
    public static Book newBook(String isbn, String title, int copies) throws ValidationException {
        return new Book(isbn, title, copies, copies);
    }

    public String getIsbn() { return isbn; }
    public String getTitle() { return title; }
    public int getTotalCopies() { return totalCopies; }
    public int getAvailableCopies() { return availableCopies; }
    public boolean isAvailable() { return availableCopies > 0; }

    /** Removes one copy from the shelf (a loan is issued). */
    public void takeCopy() throws RuleViolationException {
        if (availableCopies == 0) {
            throw new RuleViolationException("No copy of \"" + title + "\" is available.");
        }
        availableCopies--;
    }

    /** Puts one copy back on the shelf (a loan is returned). */
    public void returnCopy() throws RuleViolationException {
        if (availableCopies >= totalCopies) {
            throw new RuleViolationException("All copies of \"" + title + "\" are already on the shelf.");
        }
        availableCopies++;
    }

    /** Edits the title and total copies. The new total cannot be lower than the copies currently lent out. */
    public void changeDetails(String newTitle, int newTotalCopies) throws LibraryException {
        String cleanTitle = Validator.requireText(newTitle, "Book title", MAX_TITLE_LENGTH);
        int copiesOut = totalCopies - availableCopies;
        if (newTotalCopies < 1) throw new ValidationException("A book must have at least 1 copy.");
        if (newTotalCopies < copiesOut) {
            throw new RuleViolationException("Total copies cannot be lower than the " + copiesOut
                    + " copies currently on loan.");
        }
        this.title = cleanTitle;
        this.totalCopies = newTotalCopies;
        this.availableCopies = newTotalCopies - copiesOut;
    }

    @Override public String toString() { return title + " (ISBN: " + isbn + ")"; }
}
