package io.endeavour.stocks.vo;

import java.math.BigDecimal;
import java.util.Objects;

public class TopStockBySectorVO {
    private int sectorId;
    private String sectorName;
    private String tickerSymbol;
    private String tickerName;
    private BigDecimal marketCap;

    public TopStockBySectorVO(int sectorId, String sectorName, String tickerSymbol, String tickerName, BigDecimal marketCap) {
        this.sectorId = sectorId;
        this.sectorName = sectorName;
        this.tickerSymbol = tickerSymbol;
        this.tickerName = tickerName;
        this.marketCap = marketCap;
    }

    public int getSectorId() {
        return sectorId;
    }

    public String getSectorName() {
        return sectorName;
    }

    public String getTickerSymbol() {
        return tickerSymbol;
    }

    public String getTickerName() {
        return tickerName;
    }

    public BigDecimal getMarketCap() {
        return marketCap;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        TopStockBySectorVO that = (TopStockBySectorVO) o;
        return sectorId == that.sectorId;
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(sectorId);
    }

    @Override
    public String toString() {
        return "TopStockBySectorVO{" +
                "sectorId=" + sectorId +
                ", sectorName='" + sectorName + '\'' +
                ", tickerSymbol='" + tickerSymbol + '\'' +
                ", tickerName='" + tickerName + '\'' +
                ", marketCap=" + marketCap +
                '}';
    }
}
