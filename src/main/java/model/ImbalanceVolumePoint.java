package model;

public final class ImbalanceVolumePoint extends MarketDataPoint {
    public static final double MIN_VOLUME = 0.0;

    private Double positiveImbalanceVol;
    private Double negativeImbalanceVol;

    public ImbalanceVolumePoint(final int intervalIndex, final String interval,
                                final Double positiveImbalanceVol,
                                final Double negativeImbalanceVol) {
        super(intervalIndex, interval);
        this.positiveImbalanceVol = positiveImbalanceVol;
        this.negativeImbalanceVol = negativeImbalanceVol;
    }

    @Override
    public String validate() {
        if (positiveImbalanceVol == null) {
            return "PositiveImbalanceVol is null; interval skipped.";
        }

        if (positiveImbalanceVol < MIN_VOLUME) {
            return "PositiveImbalanceVol " + positiveImbalanceVol
                    + " is below the minimum allowed value 0; interval skipped.";
        }

        if (negativeImbalanceVol == null) {
            return "NegativeImbalanceVol is null; interval skipped.";
        }

        if (negativeImbalanceVol < MIN_VOLUME) {
            return "NegativeImbalanceVol " + negativeImbalanceVol
                    + " is below the minimum allowed value 0; interval skipped.";
        }

        return null;
    }

    public Double getPositiveImbalanceVol() {
        return positiveImbalanceVol;
    }

    public void setPositiveImbalanceVol(final Double positiveImbalanceVol) {
        this.positiveImbalanceVol = positiveImbalanceVol;
    }

    public Double getNegativeImbalanceVol() {
        return negativeImbalanceVol;
    }

    public void setNegativeImbalanceVol(final Double negativeImbalanceVol) {
        this.negativeImbalanceVol = negativeImbalanceVol;
    }
}
