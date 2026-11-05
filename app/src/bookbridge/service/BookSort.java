package bookbridge.service;

import bookbridge.model.Book;
import java.util.Comparator;

/** Ways to sort the book list. Each constant carries its own Comparator. */
public enum BookSort {
    TITLE(Comparator.comparing((Book b) -> b.getTitle().toLowerCase(java.util.Locale.ROOT))),
    ISBN(Comparator.comparing(Book::getIsbn)),
    MOST_AVAILABLE(Comparator.comparingInt(Book::getAvailableCopies).reversed()
            .thenComparing(b -> b.getTitle().toLowerCase(java.util.Locale.ROOT)));

    private final Comparator<Book> comparator;

    BookSort(Comparator<Book> comparator) {
        this.comparator = comparator;
    }

    public Comparator<Book> comparator() {
        return comparator;
    }
}
