/**
 * Keeps four counters: what the following week did after an UP week and after a DOWN week.
 */
public class PatternCounter {
    private int upAfterUp;
    private int downAfterUp;
    private int upAfterDown;
    private int downAfterDown;

    /** Records one pair of weeks: what last week did, and what the week after it did. */
    public void record(boolean lastWeekUp, boolean thisWeekUp) {
        if (lastWeekUp) {
            if (thisWeekUp) {
                upAfterUp++;
            } else {
                downAfterUp++;
            }
        } else {
            if (thisWeekUp) {
                upAfterDown++;
            } else {
                downAfterDown++;
            }
        }
    }

    /** How many times a week followed an UP week (true) or a DOWN week (false). */
    public int timesAfter(boolean lastWeekUp) {
        if (lastWeekUp) {
            return upAfterUp + downAfterUp;
        }
        return upAfterDown + downAfterDown;
    }

    /** How many of those following weeks were UP. */
    public int upTimesAfter(boolean lastWeekUp) {
        if (lastWeekUp) {
            return upAfterUp;
        }
        return upAfterDown;
    }
}
