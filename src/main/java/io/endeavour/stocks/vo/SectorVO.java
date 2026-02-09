package io.endeavour.stocks.vo;

import java.util.List;
import java.util.Objects;

public class SectorVO {

    private String sectorName;
    private int sectorID;
    private List<StockVO> topStocks;

    public String getSectorName() {
        return sectorName;
    }

    public void setSectorName(String sectorName) {
        this.sectorName = sectorName;
    }

    public int getSectorID() {
        return sectorID;
    }

    public void setSectorID(int sectorID) {
        this.sectorID = sectorID;
    }

    public List<StockVO> getTopStocks() {
        return topStocks;
    }

    public void setTopStocks(List<StockVO> topStocks) {
        this.topStocks = topStocks;
    }

    @Override
    public String toString() {
        return "SectorVO{" +
                "sectorName='" + sectorName + '\'' +
                ", sectorID=" + sectorID +
                ", topStocks=" + topStocks +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        SectorVO sectorVO = (SectorVO) o;
        return getSectorID() == sectorVO.getSectorID();
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(getSectorID());
    }
}
