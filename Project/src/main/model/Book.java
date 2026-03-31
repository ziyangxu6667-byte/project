package model;


import org.json.JSONObject;
import persistence.Writable;

/**
 * Represents a book that the user is reading or has finished reading.
 */
public class Book implements Writable {
    private String title;
    private int totalPages;
    private int currentPage;
    private boolean isCompleted;

    // REQUIRES: totalPages > 0
    // EFFECTS: constructs a book with given title and totalPages,
    //          sets currentPage to 0 and isCompleted to false
    public Book(String title, int totalPages) {
        this.title = title;
        this.totalPages = totalPages;
        this.currentPage = 0;
        this.isCompleted = false;
    }

    // EFFECTS: returns title of this book
    public String getTitle() {
        return title;
    }

    // EFFECTS: returns total number of pages in this book
    public int getTotalPages() {
        return totalPages;
    }

    // EFFECTS: return current number of pages have been read
    public int getCurrentPage() {
        return currentPage;
    }

    // EFFECTS: returns true if this book is completed
    public boolean isCompleted() {
        return isCompleted;
    }

    // REQUIRES: 0 <= page <= totalPages
    // MODIFIES: this
    // EFFECTS: updates current page; updates completion status; logs changes
    public void updateProgress(int page) {
        int oldPage = currentPage;
        boolean wasCompleted = isCompleted;

        currentPage = page;
        isCompleted = (currentPage == totalPages);

        // log only if something actually changed
        if (oldPage != currentPage) {
            EventLog.getInstance().logEvent(new Event(
                    "Updated progress: " + title + " to " + currentPage + "/" + totalPages
            ));
        }

        // log completion transition as a separate event
        if (!wasCompleted && isCompleted) {
            EventLog.getInstance().logEvent(new Event(
                    "Completed book: " + title
            ));
        }
    }

    // === JSON ===
    // EFFECTS: returns this book as a JSON object
    @Override
    public JSONObject toJson() {
        JSONObject json = new JSONObject();
        json.put("title", title);
        json.put("totalPages", totalPages);
        json.put("currentPage", currentPage);
        json.put("isCompleted", isCompleted);
        return json;
    }

    @Override
    public String toString() {
        return title + " (" + currentPage + "/" + totalPages + ")"
                + (isCompleted ? " [Completed]" : "");
    }
}
