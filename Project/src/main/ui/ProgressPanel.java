package ui;

import model.Book;
import model.ReadingTracker;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class ProgressPanel extends JPanel {

    private final ReadingTracker tracker;

    // EFFECTS: constructs panel bound to given tracker
    public ProgressPanel(ReadingTracker tracker) {
        this.tracker = tracker;
        setBorder(BorderFactory.createTitledBorder("Overall progress"));
    }

    // EFFECTS: draws a simple progress bar based on total pages read
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        List<Book> books = tracker.getBooks();
        if (books.isEmpty()) {
            g.drawString("No books yet.", 15, 40);
            return;
        }

        int totalPages = 0;
        int totalRead = 0;
        for (Book b : books) {
            totalPages += b.getTotalPages();
            totalRead += b.getCurrentPage();
        }

        if (totalPages == 0) {
            g.drawString("No page information.", 15, 40);
            return;
        }

        double fraction = (double) totalRead / totalPages;
        int barWidth = getWidth() - 40;
        int barHeight = 30;
        int x = 20;
        int y = getHeight() / 2 - barHeight / 2;

        g.drawRect(x, y, barWidth, barHeight);
        int filled = (int) Math.round(barWidth * fraction);
        g.fillRect(x, y, filled, barHeight);

        String text = "Total pages read: " + totalRead + " / " + totalPages;
        g.drawString(text, x, y - 10);
    }
}

