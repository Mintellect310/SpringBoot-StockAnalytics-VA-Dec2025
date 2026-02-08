package io.endeavour.stocks.vo;

import java.math.BigDecimal;
import java.util.Objects;

public class TopStockBySectorVO {

    private int sectorID;
    private String sectorName;
    private String tickerSymbol;
    private String tickerName;
    private BigDecimal marketCap;

    public TopStockBySectorVO(int sectorID, String sectorName, String tickerSymbol, String tickerName, BigDecimal marketCap) {
        this.sectorID = sectorID;
        this.sectorName = sectorName;
        this.tickerSymbol = tickerSymbol;
        this.tickerName = tickerName;
        this.marketCap = marketCap;
    }

    public int getSectorID() {
        return sectorID;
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
        return getSectorID() == that.getSectorID();
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(getSectorID());
    }

    @Override
    public String toString() {
        return "TopStockBySectorVO{" +
                "sectorID=" + sectorID +
                ", sectorName='" + sectorName + '\'' +
                ", tickerSymbol='" + tickerSymbol + '\'' +
                ", tickerName='" + tickerName + '\'' +
                ", marketCap=" + marketCap +
                '}';
    }
}
