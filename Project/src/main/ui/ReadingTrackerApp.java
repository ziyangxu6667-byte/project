package ui;

import model.Book;
import model.ReadingTracker;
import persistence.JsonReader;
import persistence.JsonWriter;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.List;
import java.util.Scanner;

public class ReadingTrackerApp {
    private static final String JSON_STORE = "./data/reading.json";

    private ReadingTracker tracker;
    private Scanner input;

    // JSON IO
    private JsonWriter jsonWriter;
    private JsonReader jsonReader;

    // EFFECTS: constructs the app and runs it
    public ReadingTrackerApp() {
        runTracker();
    }

    // MODIFIES: this
    // EFFECTS: runs the main loop, processing user input
    private void runTracker() {
        boolean keepGoing = true;
        String command;

        init();

        maybeOfferLoad();   

        while (keepGoing) {
            displayMenu();
            command = input.next().toLowerCase();

            if (command.equals("q")) {
                maybeOfferSave();  
                keepGoing = false;
            } else {
                processCommand(command);
            }
        }

        System.out.println("\nGoodbye! See you next time!");
    }

    // MODIFIES: this
    // EFFECTS: initializes scanner, tracker and json reader/writer
    private void init() {
        tracker = new ReadingTracker();
        input = new Scanner(System.in);
        input.useDelimiter("\r?\n|\r");

        jsonWriter = new JsonWriter(JSON_STORE);
        jsonReader = new JsonReader(JSON_STORE);
    }

    // EFFECTS: ask whether to load from file at start
    private void maybeOfferLoad() {
        System.out.print("Load your reading list from file? (y/n): ");
        String ans = input.next().trim().toLowerCase();
        if (ans.equals("y")) {
            doLoad();
        }
    }

    // EFFECTS: ask whether to save before quitting
    private void maybeOfferSave() {
        System.out.print("Save your reading list to file before quitting? (y/n): ");
        String ans = input.next().trim().toLowerCase();
        if (ans.equals("y")) {
            doSave();
        }
    }

    // MODIFIES: this
    // EFFECTS: processes user command
    private void processCommand(String command) {
        switch (command) {
            case "a":
                doAddBook();
                break;
            case "r":
                doRemoveBook();
                break;
            case "u":
                doUpdateProgress();
                break;
            case "v":
                doViewBooks();
                break;
            case "c":
                doCountCompletedBooks();
                break;
            case "s":
                doSave();
                break;
            case "l":
                doLoad();
                break;
            default:
                System.out.println("Selection not valid...");
        }
    }

    // EFFECTS: displays menu of options
    private void displayMenu() {
        System.out.println("\nSelect from:");
        System.out.println("\ta -> add a book");
        System.out.println("\tr -> remove a book");
        System.out.println("\tu -> update reading progress");
        System.out.println("\tv -> view all books");
        System.out.println("\tc -> count completed books");
        System.out.println("\ts -> save to file");
        System.out.println("\tl -> load from file");
        System.out.println("\tq -> quit");
    }

    // ======= Core features =======

    // MODIFIES: this
    // EFFECTS: adds a new book to the tracker
    private void doAddBook() {
        System.out.print("Enter book title: ");
        String title = input.next();
        System.out.print("Enter total pages: ");
        int pages = input.nextInt();

        Book newBook = new Book(title, pages);
        tracker.addBook(newBook);
        System.out.println("Book added successfully!");
    }

    // MODIFIES: this
    // EFFECTS: removes a book by title (if exists)
    private void doRemoveBook() {
        System.out.print("Enter the title of the book to remove: ");
        String title = input.next();

        List<Book> books = tracker.getBooks();
        boolean removed = false;

        for (int i = 0; i < books.size(); i++) {
            Book b = books.get(i);
            if (b.getTitle().equalsIgnoreCase(title)) {
                tracker.removeBook(b);
                removed = true;
                break;
            }
        }
        if (removed) {
            System.out.println("Book removed successfully!");
        } else {
            System.out.println("Book not found.");
        }
    }

    // MODIFIES: this
    // EFFECTS: updates reading progress for a specific book
    private void doUpdateProgress() {
        System.out.print("Enter the title of the book: ");
        String title = input.next();
        List<Book> books = tracker.getBooks();
        boolean found = false;

        for (Book b : books) {
            if (b.getTitle().equalsIgnoreCase(title)) {
                System.out.print("Enter current page: ");
                int page = input.nextInt();
                b.updateProgress(page);
                System.out.println("Progress updated!");
                found = true;
                break;
            }
        }
        if (!found) {
            System.out.println("Book not found.");
        }
    }

    // EFFECTS: displays all books and their progress
    private void doViewBooks() {
        List<Book> books = tracker.getBooks();

        if (books.isEmpty()) {
            System.out.println("No books in your reading list.");
            return;
        }

        System.out.println("\nYour Books:");
        for (Book b : books) {
            System.out.println("- " + b.getTitle() + " ("
                    + b.getCurrentPage() + "/" + b.getTotalPages() + " pages)"
                    + (b.isCompleted() ? "  [Completed]" : ""));
        }
    }

    // EFFECTS: prints number of completed books
    private void doCountCompletedBooks() {
        int count = tracker.countCompletedBooks();
        System.out.println("You’ve completed " + count + " book(s).");
    }

    // ======= Persistence =======

    // EFFECTS: saves tracker to file
    private void doSave() {
        try {
            jsonWriter.open();
            jsonWriter.write(tracker);
            jsonWriter.close();
            System.out.println("Saved your reading list to: " + JSON_STORE);
        } catch (FileNotFoundException e) {
            System.out.println("Unable to write to file: " + JSON_STORE);
        }
    }

    // MODIFIES: this
    // EFFECTS: loads tracker from file
    private void doLoad() {
        try {
            tracker = jsonReader.read();  
            System.out.println("Loaded your reading list from: " + JSON_STORE);
        } catch (IOException e) {
            System.out.println("Unable to read from file: " + JSON_STORE);
        }
    }
}


