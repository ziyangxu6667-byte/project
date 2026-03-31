package persistence;

import model.Book;
import static org.junit.jupiter.api.Assertions.*;
import ca.ubc.cs.ExcludeFromJacocoGeneratedReport;

@ExcludeFromJacocoGeneratedReport
public class JsonTest {
    protected void checkBook(String title, int totalPages, int currentPage, boolean isCompleted, Book b) {
        assertEquals(title, b.getTitle());
        assertEquals(totalPages, b.getTotalPages());
        assertEquals(currentPage, b.getCurrentPage());
        assertEquals(isCompleted, b.isCompleted());
    }
}

