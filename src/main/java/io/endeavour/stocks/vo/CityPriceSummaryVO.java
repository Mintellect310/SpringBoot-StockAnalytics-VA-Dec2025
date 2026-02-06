package io.endeavour.stocks.vo;

import java.math.BigDecimal;
import java.util.Objects;

public class CityPriceSummaryVO {
    private BigDecimal openPrice;
    private BigDecimal closePrice;

    public CityPriceSummaryVO(BigDecimal openPrice, BigDecimal closePrice) {
        this.openPrice = openPrice;
        this.closePrice = closePrice;
    }

    public BigDecimal getOpenPrice() {
        return openPrice;
    }

    public BigDecimal getClosePrice() {
        return closePrice;
    }

    @Override
    public String toString() {
        return "CityPriceSummaryVO{" +
                "avgOpenPrice=" + openPrice +
                ", avgClosePrice=" + closePrice +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        CityPriceSummaryVO that = (CityPriceSummaryVO) o;
        return Objects.equals(openPrice, that.openPrice) && Objects.equals(closePrice, that.closePrice);
    }

    @Override
    public int hashCode() {
        return Objects.hash(openPrice, closePrice);
    }
}
