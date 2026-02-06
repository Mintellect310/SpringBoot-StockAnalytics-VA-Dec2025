package io.endeavour.stocks.vo;

import java.math.BigDecimal;
import java.util.Objects;

public class CityPriceInsightVO {
    private String city;
    private BigDecimal closePrice;

    public CityPriceInsightVO(String city, BigDecimal closePrice) {
        this.city = city;
        this.closePrice = closePrice;
    }

    public String getCity() {
        return city;
    }

    public BigDecimal getClosePrice() {
        return closePrice;
    }

    public CityPriceInsightVO add(CityPriceInsightVO other) {
        if(!this.city.equalsIgnoreCase(other.getCity())) return null;

        return new CityPriceInsightVO(this.city, this.closePrice.add(other.getClosePrice()));
    }

    @Override
    public String toString() {
        return "CityPriceInsightVO{" +
                "city='" + city + '\'' +
                ", closePrice=" + closePrice +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        CityPriceInsightVO that = (CityPriceInsightVO) o;
        return Objects.equals(city, that.city) && Objects.equals(closePrice, that.closePrice);
    }

    @Override
    public int hashCode() {
        return Objects.hash(city, closePrice);
    }
}
