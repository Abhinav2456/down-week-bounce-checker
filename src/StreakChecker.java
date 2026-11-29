import java.util.ArrayList;

/**
 * Streak mode: what did the stock do the week after 2 DOWN weeks in a row?
 * If "bouncing back" is real, it should show up more strongly after a longer slide.
 */
public class StreakChecker {
    private int timesSeen;
    private int upAfter;

    public void run(ArrayList<Boolean> isUp) {
        // Start at k = 2 because a streak needs the two weeks before week k.
        for (int k = 2; k < isUp.size(); k++) {
            if (!isUp.get(k - 2) && !isUp.get(k - 1)) {
                timesSeen++;
                if (isUp.get(k)) {
                    upAfter++;
                }
            }
        }
    }

    public int getTimesSeen() {
        return timesSeen;
    }

    public int getUpAfter() {
        return upAfter;
    }

    /** True when the two most recent weeks were both DOWN, so the streak applies to next week. */
    public static boolean endsOnStreak(ArrayList<Boolean> isUp) {
        int n = isUp.size();
        return n >= 2 && !isUp.get(n - 2) && !isUp.get(n - 1);
    }
}
