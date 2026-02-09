package io.endeavour.stocks.vo;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class SectorWithTop3StocksVO {
    private int sectorId;
    private String sectorName;
    private List<SFMarketCapOnlyVO> topStocks;

    public SectorWithTop3StocksVO(int sectorId, String sectorName) {
        this.sectorId = sectorId;
        this.sectorName = sectorName;
        this.topStocks = new ArrayList<>();
    }

    public int getSectorId() {
        return sectorId;
    }

    public String getSectorName() {
        return sectorName;
    }

    public List<SFMarketCapOnlyVO> getTopStocks() {
        return topStocks;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        SectorWithTop3StocksVO sectorWithTop3StocksVO = (SectorWithTop3StocksVO) o;
        return sectorId == sectorWithTop3StocksVO.sectorId;
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(sectorId);
    }
}
