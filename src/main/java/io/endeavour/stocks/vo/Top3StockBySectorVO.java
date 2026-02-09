package io.endeavour.stocks.vo;

import java.math.BigDecimal;
import java.util.Objects;

public class Top3StockBySectorVO extends TopStockBySectorVO {
    private int sectorRank;

    public Top3StockBySectorVO(int sectorId, String sectorName, String tickerSymbol, String tickerName, BigDecimal marketCap, int sectorRank) {
        super(sectorId, sectorName, tickerSymbol, tickerName, marketCap);
        this.sectorRank = sectorRank;
    }

    public int getSectorRank() {
        return sectorRank;
    }

    public void setSectorRank(int sectorRank) {
        this.sectorRank = sectorRank;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        Top3StockBySectorVO that = (Top3StockBySectorVO) o;
        return this.getSectorId() == that.getSectorId() && sectorRank == that.sectorRank;
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), getSectorId(), sectorRank);
    }
}
