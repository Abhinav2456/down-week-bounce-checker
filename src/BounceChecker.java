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

        ArrayList<Boolean> isUp = labelWeeks(weeks);
        int upWeeks = 0;
        for (boolean up : isUp) {
            if (up) {
                upWeeks++;
            }
        }
        System.out.printf("Overall: %.1f%% of weeks were UP (%d of %d)%n",
                percent(upWeeks, isUp.size()), upWeeks, isUp.size());

        Backtest backtest = new Backtest();
        backtest.run(isUp);
        PatternCounter counter = backtest.getCounter();

        System.out.println();
        System.out.println("What happened the week AFTER...");
        printPattern("a DOWN week:", counter, false);
        printPattern("an UP week: ", counter, true);

        printBacktest(backtest);

        boolean lastWeekUp = isUp.get(isUp.size() - 1);
        System.out.println();
        System.out.println("Next week (after the week of " + last.getDate()
                + ", which was " + upOrDown(lastWeekUp) + "):");
        System.out.println("  Prediction: " + upOrDown(counter.predictUp(lastWeekUp)));
    }

    private static void printBacktest(Backtest backtest) {
        int tested = backtest.getWeeksTested();
        double ruleAccuracy = percent(backtest.getRuleCorrect(), tested);
        double alwaysUpAccuracy = percent(backtest.getAlwaysUpCorrect(), tested);
        double difference = ruleAccuracy - alwaysUpAccuracy;

        System.out.println();
        System.out.println("Testing the rule on past weeks (each week guessed using only earlier weeks):");
        System.out.println("  Weeks tested:           " + tested);
        System.out.printf("  Bounce rule accuracy:   %.1f%%%n", ruleAccuracy);
        System.out.printf("  \"Always UP\" accuracy:   %.1f%%%n", alwaysUpAccuracy);
        if (difference > 0) {
            System.out.printf("  Result: the bounce rule beat always guessing UP by %.1f points%n", difference);
        } else {
            System.out.printf("  Result: the bounce rule did NOT beat always guessing UP (%+.1f points)%n", difference);
        }
    }

    private static String upOrDown(boolean up) {
        return up ? "UP" : "DOWN";
    }

    private static void printPattern(String label, PatternCounter counter, boolean lastWeekUp) {
        int times = counter.timesAfter(lastWeekUp);
        int ups = counter.upTimesAfter(lastWeekUp);
        System.out.printf("  %s  UP %.1f%% of the time (%d of %d)%n",
                label, percent(ups, times), ups, times);
    }

    /**
     * Returns one label per week starting from the SECOND week, because the very first
     * week has no earlier close to compare with. So isUp.get(k) describes weeks.get(k + 1).
     * A week that closed exactly flat counts as DOWN, since the question is "did it go up?".
     */
    static ArrayList<Boolean> labelWeeks(ArrayList<Week> weeks) {
        ArrayList<Boolean> isUp = new ArrayList<>();
        for (int i = 1; i < weeks.size(); i++) {
            isUp.add(weeks.get(i).getClose() > weeks.get(i - 1).getClose());
        }
        return isUp;
    }

    static double percent(int part, int whole) {
        if (whole == 0) {
            return 0;
        }
        return 100.0 * part / whole;
    }
}
