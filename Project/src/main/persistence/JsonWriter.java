package persistence;

import model.ReadingTracker;
import org.json.JSONObject;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;

// Writes JSON representation of ReadingTracker to file
public class JsonWriter {
    private static final int TAB = 4;
    private PrintWriter writer;
    private final String destination;

    // EFFECTS: constructs writer to write to destination file
    public JsonWriter(String destination) {
        this.destination = destination;
    }

    // MODIFIES: this
    // EFFECTS: opens writer; throws FileNotFoundException if destination file cannot be opened
    public void open() throws FileNotFoundException {
        writer = new PrintWriter(new File(destination));
    }

    // MODIFIES: this
    // EFFECTS: writes JSON representation of tracker to file
    public void write(ReadingTracker rt) {
        JSONObject json = rt.toJson();      // ReadingTracker implements Writable
        saveToFile(json.toString(TAB));     // pretty-print with indentation
    }

    // MODIFIES: this
    // EFFECTS: closes writer
    public void close() {
        if (writer != null) {
            writer.close();
        }
    }

    // MODIFIES: this
    // EFFECTS: writes string to file
    private void saveToFile(String json) {
        writer.print(json);
    }
}
