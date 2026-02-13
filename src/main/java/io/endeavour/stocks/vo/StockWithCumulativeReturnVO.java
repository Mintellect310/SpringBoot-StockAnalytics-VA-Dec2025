package io.endeavour.stocks.vo;

import java.math.BigDecimal;
import java.util.Objects;

public class StockWithCumulativeReturnVO {
    private String tickerSymbol;
    private String tickerName;
    private BigDecimal cumulativeReturn;

    public StockWithCumulativeReturnVO(String tickerSymbol, String tickerName, BigDecimal cumulativeReturn) {
        this.tickerSymbol = tickerSymbol;
        this.tickerName = tickerName;
        this.cumulativeReturn = cumulativeReturn;
    }

    public String getTickerSymbol() {
        return tickerSymbol;
    }

    public void setTickerSymbol(String tickerSymbol) {
        this.tickerSymbol = tickerSymbol;
    }

    public String getTickerName() {
        return tickerName;
    }

    public void setTickerName(String tickerName) {
        this.tickerName = tickerName;
    }

    public BigDecimal getCumulativeReturn() {
        return cumulativeReturn;
    }

    public void setCumulativeReturn(BigDecimal cumulativeReturn) {
        this.cumulativeReturn = cumulativeReturn;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        StockWithCumulativeReturnVO that = (StockWithCumulativeReturnVO) o;
        return Objects.equals(tickerSymbol, that.tickerSymbol);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(tickerSymbol);
    }

    @Override
    public String toString() {
        return "StockWithCumulativeReturnVO{" +
                "tickerSymbol='" + tickerSymbol + '\'' +
                ", tickerName='" + tickerName + '\'' +
                ", cumulativeReturn=" + cumulativeReturn +
                '}';
    }
}
