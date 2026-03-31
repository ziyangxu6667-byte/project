package persistence;

import model.ReadingTracker;
import model.Book;
import org.junit.jupiter.api.Test;
import java.io.IOException;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import ca.ubc.cs.ExcludeFromJacocoGeneratedReport;

@ExcludeFromJacocoGeneratedReport
class JsonReaderTest extends JsonTest {

    @Test
    void testReaderNonExistentFile() {
        JsonReader reader = new JsonReader("./data/noSuchFile.json");
        assertThrows(IOException.class, reader::read);
    }

    @Test
    void testReaderEmptyTracker() {
        JsonReader reader = new JsonReader("./data/testReaderEmptyTracker.json");
        try {
            ReadingTracker rt = reader.read();
            assertTrue(rt.getBooks().isEmpty());
            assertEquals(0, rt.countCompletedBooks());
        } catch (IOException e) {
            fail("Couldn't read from file");
        }
    }

    @Test
    void testReaderGeneralTracker() {
        JsonReader reader = new JsonReader("./data/testReaderGeneralTracker.json");
        try {
            ReadingTracker rt = reader.read();
            List<Book> books = rt.getBooks();
            assertEquals(3, books.size());
            checkBook("Clean Code", 464, 120, false, books.get(0));
            checkBook("Effective Java", 416, 416, true, books.get(1));
            assertEquals(2, rt.countCompletedBooks());
        } catch (IOException e) {
            fail("Couldn't read from file");
        }
    }
}

