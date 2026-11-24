package model;

public final class GridLoadPredictionPoint extends MarketDataPoint {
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
        if (quantity == null) {
            return "Quantity is null; interval skipped.";
        }

        if (quantity < MIN_VALUE) {
            return "Quantity " + quantity
                    + " is below the minimum allowed value 0; interval skipped.";
        }

        if (reservesRequiredMW == null) {
            return "ReservesRequiredMW is null; interval skipped.";
        }

        if (reservesRequiredMW <= MIN_VALUE) {
            return "ReservesRequiredMW " + reservesRequiredMW
                    + " is not positive; interval skipped.";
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
