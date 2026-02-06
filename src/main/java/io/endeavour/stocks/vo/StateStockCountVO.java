package io.endeavour.stocks.vo;

import java.util.Objects;

public class StateStockCountVO {
    private Integer stockCount;

    public StateStockCountVO(Integer stockCount) {
        this.stockCount = stockCount;
    }

    public Integer getStockCount() {
        return stockCount;
    }

    @Override
    public String toString() {
        return "StateStockCountVO{" +
                "stockCount=" + stockCount +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        StateStockCountVO that = (StateStockCountVO) o;
        return Objects.equals(stockCount, that.stockCount);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(stockCount);
    }
}
