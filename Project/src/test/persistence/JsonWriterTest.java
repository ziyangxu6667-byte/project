package persistence;

import model.ReadingTracker;
import model.Book;
import org.junit.jupiter.api.Test;
import java.io.IOException;
import java.io.FileNotFoundException;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import ca.ubc.cs.ExcludeFromJacocoGeneratedReport;

@ExcludeFromJacocoGeneratedReport
class JsonWriterTest extends JsonTest {

    @Test
    void testWriterInvalidFile() {
        JsonWriter writer = new JsonWriter("./data/my\0illegal:fileName.json");
        assertThrows(FileNotFoundException.class, writer::open);
    }

    @Test
    void testWriterEmptyTracker() {
        try {
            ReadingTracker rt = new ReadingTracker();
            JsonWriter writer = new JsonWriter("./data/testWriterEmptyTracker.json");
            writer.open();
            writer.write(rt);
            writer.close();

            JsonReader reader = new JsonReader("./data/testWriterEmptyTracker.json");
            rt = reader.read();
            assertTrue(rt.getBooks().isEmpty());
            assertEquals(0, rt.countCompletedBooks());
        } catch (IOException e) {
            fail("Exception should not have been thrown");
        }
    }

    @Test
    void testWriterGeneralTracker() {
        try {
            ReadingTracker rt = new ReadingTracker();
            Book a = new Book("Refactoring", 448);
            a.updateProgress(300);
            rt.addBook(a);
            Book b = new Book("Design Patterns", 395);
            b.updateProgress(395);
            rt.addBook(b);

            JsonWriter writer = new JsonWriter("./data/testWriterGeneralTracker.json");
            writer.open();
            writer.write(rt);
            writer.close();

            JsonReader reader = new JsonReader("./data/testWriterGeneralTracker.json");
            ReadingTracker re = reader.read();
            List<Book> books = re.getBooks();
            assertEquals(2, books.size());
            checkBook("Refactoring", 448, 300, false, books.get(0));
            checkBook("Design Patterns", 395, 395, true, books.get(1));
            assertEquals(1, re.countCompletedBooks());
        } catch (IOException e) {
            fail("Exception should not have been thrown");
        }
    }
}

