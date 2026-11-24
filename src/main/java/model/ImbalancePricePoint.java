package model;

public final class ImbalancePricePoint extends MarketDataPoint {
    public static final double MIN_PRICE = -15000.0;
    public static final double MAX_PRICE = 15000.0;

    private Double positiveImbalancePrice;
    private Double negativeImbalancePrice;

    public ImbalancePricePoint(final int intervalIndex, final String interval,
                               final Double positiveImbalancePrice,
                               final Double negativeImbalancePrice) {
        super(intervalIndex, interval);
        this.positiveImbalancePrice = positiveImbalancePrice;
        this.negativeImbalancePrice = negativeImbalancePrice;
    }

    @Override
    public String validate() {
        if (positiveImbalancePrice == null) {
            return "PositiveImbalancePrice is null; interval skipped.";
        }

        if (positiveImbalancePrice > MAX_PRICE || positiveImbalancePrice < MIN_PRICE) {
            return "PositiveImbalancePrice " + positiveImbalancePrice
                    + " exceeds the maximum allowed value 15000 EUR/MWh; interval skipped.";
        }

        if (negativeImbalancePrice == null) {
            return "NegativeImbalancePrice is null; interval skipped.";
        }

        if (negativeImbalancePrice > MAX_PRICE || negativeImbalancePrice < MIN_PRICE) {
            return "NegativeImbalancePrice " + negativeImbalancePrice
                    + " exceeds the maximum allowed value 15000 EUR/MWh; interval skipped.";
        }

        return null;
    }

    public Double getPositiveImbalancePrice() {
        return positiveImbalancePrice;
    }

    public void setPositiveImbalancePrice(final Double positiveImbalancePrice) {
        this.positiveImbalancePrice = positiveImbalancePrice;
    }

    public Double getNegativeImbalancePrice() {
        return negativeImbalancePrice;
    }

    public void setNegativeImbalancePrice(final Double negativeImbalancePrice) {
        this.negativeImbalancePrice = negativeImbalancePrice;
    }
}
