package model;

public class GridLoadPredictionPoint extends MarketDataPoint {
    public static final double MIN_VALUE = 0.0;

    private Double quantity;
    private Double reservesRequiredMW;

    public GridLoadPredictionPoint(final int intervalIndex, final String interval,
                                   final Double quantity,
                                   final Double reservesRequiredMW) {
        super(intervalIndex, interval);
        this.quantity = quantity;
        this.reservesRequiredMW = reservesRequiredMW;
    }

    @Override
    public String validate() {
        if (quantity == null || quantity < MIN_VALUE) {
            return "Invalid quantity " + getIntervalIndex();
        }
        if (reservesRequiredMW == null || reservesRequiredMW <= MIN_VALUE) {
            return "Invalid reservesRequiredMW " + getIntervalIndex();
        }
        return null;
    }

    public Double getQuantity() {
        return quantity;
    }

    public void setQuantity(final Double quantity) {
        this.quantity = quantity;
    }

    public Double getReservesRequiredMW() {
        return reservesRequiredMW;
    }

    public void setReservesRequiredMW(final Double reservesRequiredMW) {
        this.reservesRequiredMW = reservesRequiredMW;
    }
}
