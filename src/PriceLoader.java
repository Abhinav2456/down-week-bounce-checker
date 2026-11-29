import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;

/**
 * Reads a CSV of weekly prices into a list of Week objects, oldest week first.
 */
public class PriceLoader {

    public ArrayList<Week> load(String path) throws IOException {
        ArrayList<Week> weeks = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(path))) {
            String[] columns = reader.readLine().split(",");
            int closeColumn = findCloseColumn(columns);

            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                // Both Alpha Vantage and Yahoo put the date in the first column.
                weeks.add(new Week(parts[0].trim(), Double.parseDouble(parts[closeColumn].trim())));
            }
        }

        // Alpha Vantage lists the newest week first, but the counting needs oldest first.
        // Dates are written YYYY-MM-DD, so comparing them as plain text puts them in time order.
        weeks.sort((a, b) -> a.getDate().compareTo(b.getDate()));
        return weeks;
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
