package ui;

import model.Book;
import model.ReadingTracker;
import model.Event;
import model.EventLog;
import persistence.JsonReader;
import persistence.JsonWriter;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.List;

/**
 * Graphical user interface for the Reading Tracker application.
 * Supports viewing and managing the list of books and saving/loading from file.
 */
public class ReadingTrackerGUI extends JFrame {

    private static final String JSON_STORE = "./data/reading.json";

    private final ReadingTracker tracker;
    private final JsonWriter jsonWriter;
    private final JsonReader jsonReader;

    private DefaultListModel<Book> listModel;
    private JList<Book> bookList;
    private JLabel statusLabel;
    private ProgressPanel progressPanel;

    // EFFECTS: constructs the GUI window and initializes components
    public ReadingTrackerGUI() {
        super("Reading Tracker");

        tracker = new ReadingTracker();
        jsonWriter = new JsonWriter(JSON_STORE);
        jsonReader = new JsonReader(JSON_STORE);

        initFrame();
        initMenuBar();
        initMainPanel();
        initWindowCloseBehaviour();

        refreshBookList();
        setVisible(true);

        promptLoadOnStart();
    }

    // EFFECTS: sets up basic window properties
    private void initFrame() {
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        setPreferredSize(new Dimension(650, 400));
        ((JPanel) getContentPane()).setBorder(new EmptyBorder(10, 10, 10, 10));
        setLayout(new BorderLayout(10, 10));
        setLocationRelativeTo(null);
        setResizable(false);
    }

    // EFFECTS: creates the menu bar with File and Actions menus
    private void initMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        JMenu fileMenu = new JMenu("File");
        JMenuItem loadItem = new JMenuItem("Load from file");
        JMenuItem saveItem = new JMenuItem("Save to file");
        JMenuItem quitItem = new JMenuItem("Quit");

        loadItem.addActionListener(e -> doLoad());
        saveItem.addActionListener(e -> doSave());
        quitItem.addActionListener(e -> handleQuit());

        fileMenu.add(loadItem);
        fileMenu.add(saveItem);
        fileMenu.addSeparator();
        fileMenu.add(quitItem);

        JMenu actionsMenu = new JMenu("Actions");
        JMenuItem addItem = new JMenuItem("Add book");          // ✅ fixed
        JMenuItem updateItem = new JMenuItem("Update progress");
        JMenuItem markCompletedItem = new JMenuItem("Mark as completed");
        JMenuItem removeItem = new JMenuItem("Remove book");
        JMenuItem countCompletedItem = new JMenuItem("Count completed books");

        addItem.addActionListener(e -> handleAddBook());
        updateItem.addActionListener(e -> handleUpdateProgress());
        markCompletedItem.addActionListener(e -> handleMarkCompleted());
        removeItem.addActionListener(e -> handleRemoveBook());
        countCompletedItem.addActionListener(e -> showCompletedCount());

        actionsMenu.add(addItem);
        actionsMenu.add(updateItem);
        actionsMenu.add(markCompletedItem);
        actionsMenu.add(removeItem);
        actionsMenu.addSeparator();
        actionsMenu.add(countCompletedItem);

        menuBar.add(fileMenu);
        menuBar.add(actionsMenu);
        setJMenuBar(menuBar);
    }

    // EFFECTS: builds the main content panel: list of books, buttons, and progress panel
    private void initMainPanel() {
        listModel = new DefaultListModel<>();
        bookList = new JList<>(listModel);
        bookList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        bookList.setCellRenderer(new BookCellRenderer());

        JScrollPane scrollPane = new JScrollPane(bookList);
        scrollPane.setPreferredSize(new Dimension(350, 250));

        JPanel buttonPanel = buildButtonPanel();

        progressPanel = new ProgressPanel(tracker);
        progressPanel.setPreferredSize(new Dimension(200, 120));

        JPanel leftPanel = new JPanel(new BorderLayout(5, 5));
        leftPanel.add(new JLabel("Books in your reading list:"), BorderLayout.NORTH);
        leftPanel.add(scrollPane, BorderLayout.CENTER);

        JPanel rightPanel = new JPanel();
        rightPanel.setLayout(new BoxLayout(rightPanel, BoxLayout.Y_AXIS));
        rightPanel.add(buttonPanel);
        rightPanel.add(Box.createVerticalStrut(10));
        rightPanel.add(progressPanel);

        statusLabel = new JLabel("Welcome to Reading Tracker.");
        add(leftPanel, BorderLayout.CENTER);
        add(rightPanel, BorderLayout.EAST);
        add(statusLabel, BorderLayout.SOUTH);

        pack();
    }

    // EFFECTS: creates a panel with the main action buttons
    private JPanel buildButtonPanel() {
        JButton addButton = new JButton("Add");
        JButton updateButton = new JButton("Update");
        JButton markCompletedButton = new JButton("Mark completed");
        JButton removeButton = new JButton("Remove");
        JButton countButton = new JButton("Count completed");

        addButton.addActionListener(e -> handleAddBook());
        updateButton.addActionListener(e -> handleUpdateProgress());
        markCompletedButton.addActionListener(e -> handleMarkCompleted());
        removeButton.addActionListener(e -> handleRemoveBook());
        countButton.addActionListener(e -> showCompletedCount());

        JPanel panel = new JPanel();
        panel.setBorder(BorderFactory.createTitledBorder("Quick actions"));
        panel.setLayout(new GridLayout(5, 1, 5, 5));
        panel.add(addButton);
        panel.add(updateButton);
        panel.add(markCompletedButton);
        panel.add(removeButton);
        panel.add(countButton);
        return panel;
    }

    // EFFECTS: ensures we ask about saving when user closes the window
    private void initWindowCloseBehaviour() {
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                handleQuit();
            }
        });
    }

    // MODIFIES: this
    // EFFECTS: repopulates the list model from tracker and updates progress panel
    private void refreshBookList() {
        listModel.clear();
        List<Book> books = tracker.getBooks();
        for (Book b : books) {
            listModel.addElement(b);
        }
        progressPanel.repaint();
    }

    // EFFECTS: prompts user to load data at application start
    private void promptLoadOnStart() {
        int choice = JOptionPane.showConfirmDialog(
                this,
                "Load your reading list from file?",
                "Load data",
                JOptionPane.YES_NO_OPTION
        );
        if (choice == JOptionPane.YES_OPTION) {
            doLoad();
        }
    }

    // MODIFIES: this
    // EFFECTS: handles adding a book using dialog boxes
    private void handleAddBook() {
        String title = JOptionPane.showInputDialog(
                this,
                "Enter book title:",
                "Add book",
                JOptionPane.PLAIN_MESSAGE
        );

        if (title == null || title.trim().isEmpty()) {
            return;
        }

        String pagesStr = JOptionPane.showInputDialog(
                this,
                "Enter total number of pages:",
                "Add book",
                JOptionPane.PLAIN_MESSAGE
        );

        if (pagesStr == null) {
            return;
        }

        try {
            int pages = Integer.parseInt(pagesStr);
            if (pages <= 0) {
                JOptionPane.showMessageDialog(
                        this,
                        "Total pages must be positive.",
                        "Invalid input",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            Book b = new Book(title.trim(), pages);
            tracker.addBook(b);
            refreshBookList();
            statusLabel.setText("Added book: " + b.getTitle());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please enter a valid integer for pages.",
                    "Invalid input",
                    JOptionPane.WARNING_MESSAGE
            );
        }
    }

    // MODIFIES: this
    // EFFECTS: updates reading progress for selected book
    private void handleUpdateProgress() {
        Book selected = bookList.getSelectedValue();
        if (selected == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select a book first.",
                    "No selection",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        String pageStr = JOptionPane.showInputDialog(
                this,
                "Enter current page (0 - " + selected.getTotalPages() + "):",
                selected.getCurrentPage()
        );

        if (pageStr == null) {
            return;
        }

        try {
            int page = Integer.parseInt(pageStr);
            if (page < 0 || page > selected.getTotalPages()) {
                JOptionPane.showMessageDialog(
                        this,
                        "Page must be between 0 and " + selected.getTotalPages() + ".",
                        "Invalid page",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }
            selected.updateProgress(page);
            refreshBookList();
            statusLabel.setText("Updated progress for: " + selected.getTitle());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please enter a valid integer for page.",
                    "Invalid input",
                    JOptionPane.WARNING_MESSAGE
            );
        }
    }

    // MODIFIES: this
    // EFFECTS: marks selected book as completed
    private void handleMarkCompleted() {
        Book selected = bookList.getSelectedValue();
        if (selected == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select a book first.",
                    "No selection",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }
        selected.updateProgress(selected.getTotalPages());
        refreshBookList();
        statusLabel.setText("Marked as completed: " + selected.getTitle());
    }

    // MODIFIES: this
    // EFFECTS: removes selected book from tracker
    private void handleRemoveBook() {
        Book selected = bookList.getSelectedValue();
        if (selected == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select a book first.",
                    "No selection",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Remove \"" + selected.getTitle() + "\" from your list?",
                "Confirm remove",
                JOptionPane.YES_NO_OPTION
        );
        if (choice == JOptionPane.YES_OPTION) {
            tracker.removeBook(selected);
            refreshBookList();
            statusLabel.setText("Removed book: " + selected.getTitle());
        }
    }

    // EFFECTS: shows number of completed books
    private void showCompletedCount() {
        int count = tracker.countCompletedBooks();
        JOptionPane.showMessageDialog(
                this,
                "You have completed " + count + " book(s).",
                "Completed books",
                JOptionPane.INFORMATION_MESSAGE
        );
        statusLabel.setText("You have completed " + count + " book(s).");
    }

    // EFFECTS: saves tracker to file
    private void doSave() {
        try {
            jsonWriter.open();
            jsonWriter.write(tracker);
            jsonWriter.close();
            statusLabel.setText("Saved reading list to " + JSON_STORE);
        } catch (FileNotFoundException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Unable to write to file: " + JSON_STORE,
                    "Save error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // MODIFIES: this
    // EFFECTS: loads tracker from file
    private void doLoad() {
        try {
            ReadingTracker loaded = jsonReader.read();

            tracker.clearBooks(); // ✅ use model method (and logs)

            for (Book b : loaded.getBooks()) {
                tracker.addBook(b);
            }

            refreshBookList();
            statusLabel.setText("Loaded reading list from " + JSON_STORE);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Unable to read from file: " + JSON_STORE,
                    "Load error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // EFFECTS: prints all events in the EventLog to the console
    private void printEventLog() {
        for (Event e : EventLog.getInstance()) {
            System.out.println(e);
            System.out.println();
        }
    }

    // EFFECTS: asks user whether to save before quitting, then prints event log and exits if appropriate
    private void handleQuit() {
        int choice = JOptionPane.showConfirmDialog(
                this,
                "Save your reading list before quitting?",
                "Quit",
                JOptionPane.YES_NO_CANCEL_OPTION
        );
        if (choice == JOptionPane.CANCEL_OPTION) {
            return;
        }
        if (choice == JOptionPane.YES_OPTION) {
            doSave();
        }

        printEventLog();
        dispose();
    }

    /**
     * Custom renderer so that the JList shows a readable description for each book.
     */
    private static class BookCellRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(
                JList<?> list,
                Object value,
                int index,
                boolean isSelected,
                boolean cellHasFocus
        ) {
            super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            if (value instanceof Book) {
                Book b = (Book) value;
                String text = b.getTitle()
                        + " (" + b.getCurrentPage() + "/" + b.getTotalPages() + " pages)";
                if (b.isCompleted()) {
                    text += " [Completed]";
                }
                setText(text);
            }
            return this;
        }
    }
}

