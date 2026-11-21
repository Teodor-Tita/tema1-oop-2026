package model;

public class ImbalancePricePoint extends MarketDataPoint {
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
        if (positiveImbalancePrice == null || positiveImbalancePrice < MIN_PRICE
                || positiveImbalancePrice > MAX_PRICE) {
            return "Invalid positiveImbalancePrice " + getIntervalIndex();
        }
        if (negativeImbalancePrice == null || negativeImbalancePrice < MIN_PRICE
                || negativeImbalancePrice > MAX_PRICE) {
            return "Invalid negativeImbalancePrice " + getIntervalIndex();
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
