package io.endeavour.stocks.vo;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

public class FundamentalVO {
    private String tickerSymbol;
    private String tickerName;
    private BigDecimal marketCap;
    private double currentRatio;
    private List<TradingHistoryVO> tradingHistory;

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

    public BigDecimal getMarketCap() {
        return marketCap;
    }

    public void setMarketCap(BigDecimal marketCap) {
        this.marketCap = marketCap;
    }

    public double getCurrentRatio() {
        return currentRatio;
    }

    public void setCurrentRatio(double currentRatio) {
        this.currentRatio = currentRatio;
    }

    public List<TradingHistoryVO> getTradingHistory() {
        return tradingHistory;
    }

    public void setTradingHistory(List<TradingHistoryVO> tradingHistory) {
        this.tradingHistory = tradingHistory;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        FundamentalVO that = (FundamentalVO) o;
        return Objects.equals(getTickerSymbol(), that.getTickerSymbol());
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(getTickerSymbol());
    }

    @Override
    public String toString() {
        return "FundamentalVO{" +
                "tickerSymbol='" + tickerSymbol + '\'' +
                ", tickerName='" + tickerName + '\'' +
                ", marketCap=" + marketCap +
                ", currentRatio=" + currentRatio +
                ", tradingHistory=" + tradingHistory +
                '}';
    }
}
