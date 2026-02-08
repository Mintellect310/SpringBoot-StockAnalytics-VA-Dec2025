package io.endeavour.stocks.request;

import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

public class SpecificPriceHistoryRequestVO {

    private String tickerSymbol;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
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
}
