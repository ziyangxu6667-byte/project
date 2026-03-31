package model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import java.util.List;

/**
 * Unit tests for the ReadingTracker class.
 */
public class TestReadingTracker {
    private ReadingTracker tracker;
    private Book book1;
    private Book book2;

    @BeforeEach
    void setUp() {
        tracker = new ReadingTracker();
        book1 = new Book("1984", 300);
        book2 = new Book("War and Peace", 400);
    }

    @Test
    void testConstructor() {
        List<Book> books = tracker.getBooks();
        assertNotNull(books);
        assertTrue(books.isEmpty());
    }

    @Test
    void testAddBook() {
        tracker.addBook(book1);
        assertEquals(1, tracker.getBooks().size());
        assertTrue(tracker.getBooks().contains(book1));
    }

    @Test
    void testAddDuplicateBook() {
        tracker.addBook(book1);
        tracker.addBook(book1);
        assertEquals(1, tracker.getBooks().size());
    }

    @Test
    void testRemoveBook() {
        tracker.addBook(book1);
        tracker.removeBook(book1);
        assertTrue(tracker.getBooks().isEmpty());
    }

    @Test
    void testRemoveNonexistentBook() {
        tracker.addBook(book1);
        tracker.removeBook(book2);
        assertEquals(1, tracker.getBooks().size());
    }

    @Test
    void testCountCompletedBooks() {
        tracker.addBook(book1);
        tracker.addBook(book2);

        book1.updateProgress(300); // completed
        book2.updateProgress(100); // not completed

        assertEquals(1, tracker.countCompletedBooks());
    }
}
