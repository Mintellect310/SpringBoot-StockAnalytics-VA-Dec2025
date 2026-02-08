package io.endeavour.stocks.entity.stocks;

import java.time.LocalDate;
import java.util.Objects;

public class StocksPriceHistoryPK {

    private String tickerSymbol;
    private LocalDate tradingDate;

    public String getTickerSymbol() {
        return tickerSymbol;
    }

    public void setTickerSymbol(String tickerSymbol) {
        this.tickerSymbol = tickerSymbol;
    }

    public LocalDate getTradingDate() {
        return tradingDate;
    }

    public void setTradingDate(LocalDate tradingDate) {
        this.tradingDate = tradingDate;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        StocksPriceHistoryPK that = (StocksPriceHistoryPK) o;
        return Objects.equals(getTickerSymbol(), that.getTickerSymbol()) && Objects.equals(getTradingDate(), that.getTradingDate());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getTickerSymbol(), getTradingDate());
    }
}
