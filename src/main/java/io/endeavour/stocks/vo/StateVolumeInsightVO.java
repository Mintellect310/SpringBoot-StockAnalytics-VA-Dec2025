package io.endeavour.stocks.vo;

import java.math.BigDecimal;
import java.util.Objects;

public class StateVolumeInsightVO {
    private String tickerSymbol;
    private BigDecimal totalVolume;

    public StateVolumeInsightVO(String state, BigDecimal totalVolume) {
        this.tickerSymbol = state;
        this.totalVolume = totalVolume;
    }

    public String getTickerSymbol() {
        return tickerSymbol;
    }

    public BigDecimal getTotalVolume() {
        return totalVolume;
    }

    @Override
    public String toString() {
        return "StateVolumeInsightVO{" +
                "state='" + tickerSymbol + '\'' +
                ", tradingDate=" + totalVolume +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        StateVolumeInsightVO that = (StateVolumeInsightVO) o;
        return Objects.equals(tickerSymbol, that.tickerSymbol) && Objects.equals(totalVolume, that.totalVolume);
    }

    @Override
    public int hashCode() {
        return Objects.hash(tickerSymbol, totalVolume);
    }
}
