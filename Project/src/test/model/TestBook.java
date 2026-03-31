package model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;


public class TestBook {
    private Book book;

    @BeforeEach
    void setUp() {
        book = new Book("War and Peace",400);
    }

    @Test
    void testConstructor() {
        assertEquals("War and Peace", book.getTitle());
        assertEquals(400, book.getTotalPages());
        assertEquals(0, book.getCurrentPage());
        assertFalse(book.isCompleted());
    }

    @Test
    void testUpdateProgressNotCompleted() {
        book.updateProgress(150);
        assertEquals(150, book.getCurrentPage());
        assertFalse(book.isCompleted());
    }

    @Test
    void testUpdateProgressCompleted() {
        book.updateProgress(400);
        assertEquals(400, book.getCurrentPage());
        assertTrue(book.isCompleted());
    }
}
