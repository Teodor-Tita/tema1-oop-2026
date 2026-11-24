package model;

public final class DamPricePredictionPoint extends MarketDataPoint {
    public static final double MIN_PRICE = -500.0;
    public static final double MAX_PRICE = 4000.0;
    public static final double MIN_PROBABILITY = 0.0;
    public static final double MAX_PROBABILITY = 1.0;

    private Double predictedPriceEurMwh;
    private Double spikeProbability;

    public DamPricePredictionPoint(final int intervalIndex, final String interval,
                                   final Double predictedPriceEurMwh,
                                   final Double spikeProbability) {
        super(intervalIndex, interval);
        this.predictedPriceEurMwh = predictedPriceEurMwh;
        this.spikeProbability = spikeProbability;
    }

    @Override
    public String validate() {
        if (predictedPriceEurMwh == null) {
            return "PredictedPriceEurMwh is null; interval skipped.";
        }

        if (predictedPriceEurMwh < MIN_PRICE || predictedPriceEurMwh > MAX_PRICE) {
            return "PredictedPriceEurMwh " + predictedPriceEurMwh
                    + " is outside the market range [-500, 4000] EUR/MWh; interval skipped.";
        }

        if (spikeProbability == null) {
            return "SpikeProbability is null; interval skipped.";
        }

        if (spikeProbability < MIN_PROBABILITY || spikeProbability > MAX_PROBABILITY) {
            return "SpikeProbability " + spikeProbability
                    + " is outside the valid range [0.0, 1.0]; interval skipped.";
        }

        return null;
    }

    public Double getPredictedPriceEurMwh() {
        return predictedPriceEurMwh;
    }

    public void setPredictedPriceEurMwh(final Double predictedPriceEurMwh) {
        this.predictedPriceEurMwh = predictedPriceEurMwh;
    }

    public Double getSpikeProbability() {
        return spikeProbability;
    }

    public void setSpikeProbability(final Double spikeProbability) {
        this.spikeProbability = spikeProbability;
    }
}
