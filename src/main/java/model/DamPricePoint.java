package model;

public final class DamPricePoint extends MarketDataPoint {
    public static final double MIN_PRICE = -500.0;
    public static final double MAX_PRICE = 4000.0;

    private Double priceAmount;

    public DamPricePoint(final int intervalIndex, final String interval,
                         final Double priceAmount) {
        super(intervalIndex, interval);
        this.priceAmount = priceAmount;
    }

    @Override
    public String validate() {
        if (priceAmount == null) {
            return "PriceAmount is null; interval skipped.";
        }

        if (priceAmount < MIN_PRICE || priceAmount > MAX_PRICE) {
            return "PriceAmount " + priceAmount
                    + " is outside the market range [-500, 4000] EUR/MWh; interval skipped.";
        }

        return null;
    }

    public Double getPriceAmount() {
        return priceAmount;
    }

    public void setPriceAmount(final Double priceAmount) {
        this.priceAmount = priceAmount;
    }
}
