package io.endeavour.stocks.vo;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class SubsectorTop5StocksVO {
    private String subSectorName;
    private int subSectorId;
    private String sectorName;
    private List<StockWithCumulativeReturnVO> topStocks;

    public SubsectorTop5StocksVO(String subSectorName, int subSectorId, String sectorName) {
        this.subSectorName = subSectorName;
        this.subSectorId = subSectorId;
        this.sectorName = sectorName;
        this.topStocks = new ArrayList<>();
    }

    public String getSubSectorName() {
        return subSectorName;
    }

    public void setSubSectorName(String subSectorName) {
        this.subSectorName = subSectorName;
    }

    public int getSubSectorId() {
        return subSectorId;
    }

    public void setSubSectorId(int subSectorId) {
        this.subSectorId = subSectorId;
    }

    public String getSectorName() {
        return sectorName;
    }

    public void setSectorName(String sectorName) {
        this.sectorName = sectorName;
    }

    public List<StockWithCumulativeReturnVO> getTopStocks() {
        return topStocks;
    }

    public void setTopStocks(List<StockWithCumulativeReturnVO> topStocks) {
        this.topStocks = topStocks;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        SubsectorTop5StocksVO that = (SubsectorTop5StocksVO) o;
        return subSectorId == that.subSectorId;
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(subSectorId);
    }

    @Override
    public String toString() {
        return "SubsectorTop5StocksVO{" +
                "subSectorName='" + subSectorName + '\'' +
                ", subSectorId=" + subSectorId +
                ", sectorName='" + sectorName + '\'' +
                ", topStocks.size=" + topStocks.size() +
                '}';
    }
}
