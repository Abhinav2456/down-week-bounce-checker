import java.io.IOException;
import java.util.ArrayList;

/**
 * Down-Week Bounce Checker: does Apple tend to go up the week after a down week?
 */
public class BounceChecker {
    private static final String DEFAULT_FILE = "data/AAPL.csv";

    public static void main(String[] args) throws IOException {
        ArrayList<Week> weeks = new PriceLoader().load(DEFAULT_FILE);

        Week first = weeks.get(0);
        Week last = weeks.get(weeks.size() - 1);
        System.out.println("Loaded " + weeks.size() + " weeks from " + DEFAULT_FILE
                + " (" + first.getDate() + " to " + last.getDate() + ")");
    }
}
