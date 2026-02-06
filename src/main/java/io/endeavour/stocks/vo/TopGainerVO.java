package io.endeavour.stocks.vo;

import java.math.BigDecimal;
import java.util.Objects;

public class TopGainerVO {
    private String tickerSymbol;
    private BigDecimal openPrice;
    private BigDecimal closePrice;
    private BigDecimal gainAmount;

    public TopGainerVO(String tickerSymbol, BigDecimal openPrice, BigDecimal closePrice) {
        this.tickerSymbol = tickerSymbol;
        this.openPrice = openPrice;
        this.closePrice = closePrice;
        this.gainAmount = closePrice.subtract(openPrice);
    }

    public String getTickerSymbol() {
        return tickerSymbol;
    }

    public BigDecimal getOpenPrice() {
        return openPrice;
    }

    public BigDecimal getClosePrice() {
        return closePrice;
    }

    public BigDecimal getGainAmount() {
        return gainAmount;
    }

    @Override
    public String toString() {
        return "TopGainerVO{" +
                "tickerSymbol='" + tickerSymbol + '\'' +
                ", openPrice=" + openPrice +
                ", closePrice=" + closePrice +
                ", gainAmount=" + gainAmount +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        TopGainerVO that = (TopGainerVO) o;
        return Objects.equals(tickerSymbol, that.tickerSymbol) && Objects.equals(openPrice, that.openPrice) && Objects.equals(closePrice, that.closePrice) && Objects.equals(gainAmount, that.gainAmount);
    }

    @Override
    public int hashCode() {
        return Objects.hash(tickerSymbol, openPrice, closePrice, gainAmount);
    }
}
