package model;

import java.util.List;

public class DailyDocument {
    public static final int INTERVALS_IN_ONE_DAY = 96;

    private String biddingZoneDomain;
    private String periodStart;
    private String periodEnd;
    private String resolution;
    private String priceMeasureUnit;
    private String quantityMeasureUnit;
    private String currencyUnit;
    private List<MarketDataPoint> points;

    public DailyDocument(final String biddingZoneDomain, final String periodStart,
                         final String periodEnd, final String resolution,
                         final String currencyUnit, final List<MarketDataPoint> points,
                         final String priceMeasureUnit, final String quantityMeasureUnit) {
        this.biddingZoneDomain = biddingZoneDomain;
        this.periodStart = periodStart;
        this.periodEnd = periodEnd;
        this.resolution = resolution;
        this.currencyUnit = currencyUnit;
        this.points = points;
        this.quantityMeasureUnit = quantityMeasureUnit;
        this.priceMeasureUnit = priceMeasureUnit;
    }

    public String getBiddingZoneDomain() {
        return biddingZoneDomain;
    }

    public String getPeriodStart() {
        return periodStart;
    }

    public String getPeriodEnd() {
        return periodEnd;
    }

    public String getResolution() {
        return resolution;
    }

    public String getCurrencyUnit() {
        return currencyUnit;
    }

    public String getPriceMeasureUnit() {
        return priceMeasureUnit;
    }

    public String getQuantityMeasureUnit() {
        return quantityMeasureUnit;
    }

    public List<MarketDataPoint> getPoints() {
        return points;
    }

    public void setPoints(final List<MarketDataPoint> points) {
        this.points = points;
    }

    public void setBiddingZoneDomain(final String biddingZoneDomain) {
        this.biddingZoneDomain = biddingZoneDomain;
    }

    public void setPeriodEnd(final String periodEnd) {
        this.periodEnd = periodEnd;
    }

    public void setPeriodStart(final String periodStart) {
        this.periodStart = periodStart;
    }

    public void setQuantityMeasureUnit(final String quantityMeasureUnit) {
        this.quantityMeasureUnit = quantityMeasureUnit;
    }

    public void setPriceMeasureUnit(final String priceMeasureUnit) {
        this.priceMeasureUnit = priceMeasureUnit;
    }

    public void setResolution(final String resolution) {
        this.resolution = resolution;
    }

    public void setCurrencyUnit(final String currencyUnit) {
        this.currencyUnit = currencyUnit;
    }
}
