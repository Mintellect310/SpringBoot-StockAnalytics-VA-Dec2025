package io.endeavour.stocks.vo;

import java.math.BigDecimal;
import java.util.Objects;

public class SFMarketCapOnlyVO {
    private String tickerSymbol;
    private String tickerName;
    private BigDecimal marketCap;

    public SFMarketCapOnlyVO(String tickerSymbol, String tickerName, BigDecimal marketCap) {
        this.tickerSymbol = tickerSymbol;
        this.tickerName = tickerName;
        this.marketCap = marketCap;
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
        SFMarketCapOnlyVO that = (SFMarketCapOnlyVO) o;
        return Objects.equals(tickerSymbol, that.tickerSymbol);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(tickerSymbol);
    }

    @Override
    public String toString() {
        return "SFMarketCapOnlyVO{" +
                "tickerSymbol='" + tickerSymbol + '\'' +
                ", tickerName='" + tickerName + '\'' +
                ", marketCap=" + marketCap +
                '}';
    }
}
