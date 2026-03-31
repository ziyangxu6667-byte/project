package model;

import org.json.JSONArray;
import org.json.JSONObject;
import persistence.Writable;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a reading tracker that manages a list of books the user is reading.
 * Allows adding, removing, updating, and tracking reading progress.
 */
public class ReadingTracker implements Writable {
    private final List<Book> books;

    // EFFECTS: constructs an empty reading tracker
    public ReadingTracker() {
        books = new ArrayList<>();
    }

    // MODIFIES: this
    // EFFECTS: adds the given book to the reading tracker if not already present;
    //          logs an event when a book is added
    public void addBook(Book book) {
        if (!books.contains(book)) {
            books.add(book);
            EventLog.getInstance().logEvent(new Event("Added book: " + book.getTitle()));
        }
    }

    // MODIFIES: this
    // EFFECTS: removes the given book from the tracker if present;
    //          logs an event when a book is removed
    public void removeBook(Book book) {
        boolean removed = books.remove(book);
        if (removed) {
            EventLog.getInstance().logEvent(new Event("Removed book: " + book.getTitle()));
        }
    }

    // EFFECTS: returns a copy of the list of all books in the tracker
    //          (so callers cannot mutate the internal list directly)
    public List<Book> getBooks() {
        return new ArrayList<>(books);
    }

    // EFFECTS: returns the number of completed books in the tracker
    public int countCompletedBooks() {
        int count = 0;
        for (Book book : books) {
            if (book.isCompleted()) {
                count++;
            }
        }
        return count;
    }

    // MODIFIES: this
    // EFFECTS: clears all books from the tracker and logs an event
    public void clearBooks() {
        books.clear();
        EventLog.getInstance().logEvent(new Event("Cleared reading list"));
    }

    @Override
    public JSONObject toJson() {
        JSONObject root = new JSONObject();
        root.put("books", booksToJson());
        return root;
    }

    // EFFECTS: returns all books as a JSON array
    private JSONArray booksToJson() {
        JSONArray jsonArray = new JSONArray();
        for (Book b : books) {
            jsonArray.put(b.toJson());
        }
        return jsonArray;
    }
}
