import java.util.ArrayList;

/**
 * Walks through history one week at a time and scores the bounce rule
 * against the simple strategy of always guessing UP.
 */
public class Backtest {
    private final PatternCounter counter = new PatternCounter();
    private int weeksTested;
    private int ruleCorrect;
    private int alwaysUpCorrect;

    public void run(ArrayList<Boolean> isUp) {
        for (int k = 1; k < isUp.size(); k++) {
            boolean lastWeekUp = isUp.get(k - 1);
            boolean actuallyUp = isUp.get(k);

            // Guess BEFORE this week is added to the counts. If I counted every week first
            // and then graded the rule on those same weeks, it would be peeking at the answers.
            boolean guessUp = counter.predictUp(lastWeekUp);

            weeksTested++;
            if (guessUp == actuallyUp) {
                ruleCorrect++;
            }
            if (actuallyUp) {
                alwaysUpCorrect++;
            }

            counter.record(lastWeekUp, actuallyUp);
        }
    }

    /** After run(), the counter holds every week of history, ready to predict next week. */
    public PatternCounter getCounter() {
        return counter;
    }

    public int getWeeksTested() {
        return weeksTested;
    }

    public int getRuleCorrect() {
        return ruleCorrect;
    }

    public int getAlwaysUpCorrect() {
        return alwaysUpCorrect;
    }
}
