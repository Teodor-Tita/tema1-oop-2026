package model;

public final class GridLoadPoint extends MarketDataPoint {
    public static final double MIN_VALUE = 0.0;
    public static final double MAX_VALID_CHANGE = 10000.0;

    private Double quantity;
    private Double reservesRequiredMW;

    public GridLoadPoint(final int intervalIndex, final String interval,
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

    /** verifica trecerea de 10000 MW, practic limita */
    public String validateChange(final Double previousValidQuantity) {
        if (previousValidQuantity != null
                && ((this.quantity - previousValidQuantity) > MAX_VALID_CHANGE
                || (previousValidQuantity - this.quantity > MAX_VALID_CHANGE))) {
            return "Quantity change exceeds 10000 MW compared with the previous interval;"
                    + " interval skipped.";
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
