package io.endeavour.stocks.vo;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class FundamentalsPriceHistoryResponseVO {
    private String tickerSymbol;
    private String tickerName;
    private BigDecimal marketCap;
    private double currentRatio;
    private List<TradingHistoryVO> tradingHistory;

    public FundamentalsPriceHistoryResponseVO(String tickerSymbol, String tickerName, BigDecimal marketCap, double currentRatio) {
        this.tickerSymbol = tickerSymbol;
        this.tickerName = tickerName;
        this.marketCap = marketCap;
        this.currentRatio = currentRatio;
        this.tradingHistory = new ArrayList<>();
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

    public double getCurrentRatio() {
        return currentRatio;
    }

    public List<TradingHistoryVO> getTradingHistory() {
        return tradingHistory;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        FundamentalsPriceHistoryResponseVO that = (FundamentalsPriceHistoryResponseVO) o;
        return Objects.equals(tickerSymbol, that.tickerSymbol);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(tickerSymbol);
    }
}
