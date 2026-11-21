package model;

public abstract class MarketDataPoint {
    private int intervalIndex;
    private String interval;

    public MarketDataPoint(final int intervalIndex, final String interval) {
        this.intervalIndex = intervalIndex;
        this.interval = interval;
    }

    public int getIntervalIndex() {
        return intervalIndex;
    }

    public void setIntervalIndex(final int intervalIndex) {
        this.intervalIndex = intervalIndex;
    }

    public String getInterval() {
        return interval;
    }

    public void setInterval(final String interval) {
        this.interval = interval;
    }

    public abstract String validate();
}
