package bookbridge_tsa2;

/** Represents a catalogued book and its current availability. */
public final class LibraryBook {
    private final String isbn;
    private final String title;
    private boolean available;

    public LibraryBook(String isbn, String title, boolean available) {
        this.isbn = Member.requireText(isbn, "ISBN");
        this.title = Member.requireText(title, "Book title");
        this.available = available;
    }

    public String getIsbn() { return isbn; }
    public String getTitle() { return title; }
    public boolean isAvailable() { return available; }

    public void markAvailable() { available = true; }
    public void markUnavailable() { available = false; }

    @Override public String toString() { return title + " (ISBN: " + isbn + ")"; }
}
