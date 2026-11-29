import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;

/**
 * Reads a CSV of weekly prices into a list of Week objects, oldest week first.
 * Broken rows are skipped with a warning instead of crashing the whole program.
 */
public class PriceLoader {
    // Enough to show the user what is wrong without flooding the screen if the whole file is bad.
    private static final int MAX_WARNINGS = 5;

    private int skippedRows;

    public ArrayList<Week> load(String path) throws IOException {
        if (!new File(path).isFile()) {
            throw new FileNotFoundException(path);
        }

        ArrayList<Week> weeks = new ArrayList<>();
        skippedRows = 0;

        try (BufferedReader reader = new BufferedReader(new FileReader(path))) {
            String header = reader.readLine();
            if (header == null) {
                throw new IllegalArgumentException("the file is empty: " + path);
            }
            int closeColumn = findCloseColumn(header.split(","));
            if (closeColumn == -1) {
                throw new IllegalArgumentException("no \"close\" column in the first line of " + path
                        + ", so it doesn't look like a price file");
            }

            String line;
            int lineNumber = 1;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.trim().isEmpty()) {
                    continue;
                }
                Week week = parseRow(line, closeColumn, lineNumber);
                if (week != null) {
                    weeks.add(week);
                }
            }
        }

        if (skippedRows > MAX_WARNINGS) {
            System.err.println("Warning: skipped " + skippedRows + " broken rows in total");
        }

        // Alpha Vantage lists the newest week first, but the counting needs oldest first.
        // Dates are written YYYY-MM-DD, so comparing them as plain text puts them in time order.
        weeks.sort((a, b) -> a.getDate().compareTo(b.getDate()));
        return weeks;
    }

    /** Turns one CSV row into a Week, or returns null (with a warning) if the row is broken. */
    private Week parseRow(String line, int closeColumn, int lineNumber) {
        String[] parts = line.split(",");
        if (parts.length <= closeColumn) {
            skip(lineNumber, "missing columns");
            return null;
        }

        double close;
        try {
            close = Double.parseDouble(parts[closeColumn].trim());
        } catch (NumberFormatException e) {
            skip(lineNumber, "close price \"" + parts[closeColumn].trim() + "\" is not a number");
            return null;
        }
        if (close <= 0) {
            skip(lineNumber, "close price must be above 0");
            return null;
        }

        // Both Alpha Vantage and Yahoo put the date in the first column.
        return new Week(parts[0].trim(), close);
    }

    private void skip(int lineNumber, String reason) {
        skippedRows++;
        if (skippedRows <= MAX_WARNINGS) {
            System.err.println("Warning: skipped line " + lineNumber + " (" + reason + ")");
        }
    }

    /**
     * Prefers the split-adjusted close. Apple split 7-for-1 in 2014 and 4-for-1 in 2020,
     * and with the raw close those weeks look like an 86% / 75% crash, which would be
     * counted as fake DOWN weeks.
     */
    private int findCloseColumn(String[] columns) {
        int plainClose = -1;
        for (int i = 0; i < columns.length; i++) {
            String name = columns[i].trim().toLowerCase();
            if (name.equals("adjusted close") || name.equals("adj close")) {
                return i;
            }
            if (name.equals("close")) {
                plainClose = i;
            }
        }
        return plainClose;
    }
}
