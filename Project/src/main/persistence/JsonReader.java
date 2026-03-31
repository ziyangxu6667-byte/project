package persistence;

import model.Book;
import model.ReadingTracker;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.stream.Stream;

// Reads ReadingTracker from JSON stored in a file
public class JsonReader {
    private final String source;

    public JsonReader(String source) {
        this.source = source;
    }

    // EFFECTS: reads tracker from file and returns it
    public ReadingTracker read() throws IOException {
        String jsonData = readFile(source);
        JSONObject root = new JSONObject(jsonData);
        return parseTracker(root);
    }

    private String readFile(String source) throws IOException {
        StringBuilder content = new StringBuilder();
        try (Stream<String> lines = Files.lines(Paths.get(source), StandardCharsets.UTF_8)) {
            lines.forEach(content::append);
        }
        return content.toString();
    }

    private ReadingTracker parseTracker(JSONObject root) {
        ReadingTracker rt = new ReadingTracker();
        addBooks(rt, root);
        return rt;
    }

    // MODIFIES: rt
    // EFFECTS: parses books from JSON object and adds them to tracker
    private void addBooks(ReadingTracker rt, JSONObject root) {
        JSONArray arr = root.optJSONArray("books");
        if (arr == null) return;

        for (Object o : arr) {
            JSONObject jb = (JSONObject) o;

            String title       = jb.getString("title");
            int totalPages     = jb.getInt("totalPages");
            int currentPage    = jb.getInt("currentPage");
            boolean completed  = jb.getBoolean("isCompleted");

            Book b = new Book(title, totalPages);

            if (currentPage < 0) currentPage = 0;
            if (currentPage > totalPages) currentPage = totalPages;

            b.updateProgress(currentPage);

            if (completed && currentPage != totalPages) {
                b.updateProgress(totalPages);
            }

            rt.addBook(b);
        }
    }
}

