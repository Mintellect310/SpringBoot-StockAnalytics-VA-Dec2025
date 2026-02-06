package io.endeavour.stocks.vo;

import java.math.BigDecimal;
import java.util.Objects;

public class StatePriceRangeVO {
    private BigDecimal lowPrice;
    private BigDecimal highPrice;

    public StatePriceRangeVO(BigDecimal lowPrice, BigDecimal highPrice) {
        this.lowPrice = lowPrice;
        this.highPrice = highPrice;
    }

    public BigDecimal getLowPrice() {
        return lowPrice;
    }

    public BigDecimal getHighPrice() {
        return highPrice;
    }

    @Override
    public String toString() {
        return "StatePriceRangeVO{" +
                "lowPrice=" + lowPrice +
                ", highPrice=" + highPrice +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        StatePriceRangeVO that = (StatePriceRangeVO) o;
        return Objects.equals(lowPrice, that.lowPrice) && Objects.equals(highPrice, that.highPrice);
    }

    @Override
    public int hashCode() {
        return Objects.hash(lowPrice, highPrice);
    }
}
