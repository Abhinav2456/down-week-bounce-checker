/**
 * One week of price data: the date the week ended and its closing price.
 */
public class Week {
    private final String date;
    private final double close;

    public Week(String date, double close) {
        this.date = date;
        this.close = close;
    }

    public String getDate() {
        return date;
    }

    public double getClose() {
        return close;
    }
}
