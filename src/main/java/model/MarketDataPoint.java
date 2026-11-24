package model;

public abstract class MarketDataPoint {
    private int intervalIndex;
    private String interval;

    public MarketDataPoint(final int intervalIndex, final String interval) {
        this.intervalIndex = intervalIndex;
        this.interval = interval;
    }

    public final int getIntervalIndex() {
        return intervalIndex;
    }

    public final void setIntervalIndex(final int intervalIndex) {
        this.intervalIndex = intervalIndex;
    }

    public final String getInterval() {
        return interval;
    }

    public final void setInterval(final String interval) {
        this.interval = interval;
    }

    /** e metoda abstracta ce e adaptata in celelalte clase */
    public abstract String validate();
}
