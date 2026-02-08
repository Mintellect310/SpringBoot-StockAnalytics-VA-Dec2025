package io.endeavour.stocks.entity.stocks;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * This entity class maps to the stocks fundamentals table in the database
 */
@Entity
@Table(name = "stock_fundamentals", schema = "endeavour")
public class StockFundamentals implements Comparable<StockFundamentals> {
    @Column(name = "ticker_symbol")
    @Id
    private String tickerSymbol;

    @OneToOne
    @PrimaryKeyJoinColumn
    @JsonIgnore
    private Stock stock;

    public String getTickerName() {
        return this.getStock().getTickerName();
    }

    public Stock getStock() {
        return stock;
    }

    public void setStock(Stock stock) {
        this.stock = stock;
    }

    // @Column(name = "sector_id")
    // private int sectorID;

    @ManyToOne
    @JoinColumn(name = "sector_id")
    @JsonIgnore
    private Sector sector;

    // @Column(name = "subsector_id")
    // private int subSectorID;

    @ManyToOne
    @JoinColumn(name = "subsector_id")
    @JsonIgnore
    private Subsector subsector;

    @Column(name = "market_cap")
    private BigDecimal marketCap;

    @Column(name = "current_ratio")
    private BigDecimal currentRatio;

    public String getTickerSymbol() {
        return tickerSymbol;
    }

    public void setTickerSymbol(String tickerSymbol) {
        this.tickerSymbol = tickerSymbol;
    }

    public Sector getSector() {
        return sector;
    }

    public void setSector(Sector sector) {
        this.sector = sector;
    }

    /**
     * Custom getter method to simulate a join
     * sectorName instance variable is not present in the <code>endeavour.stock_fundamentals</code> table
     * but this getter method makes Jackson library generate it on the JSON side
     *
     * @return
     */
    public String getSectorName() {
        return this.getSector().getSectorName();
    }

    public String getRandomJunk() {
        return this.getSector().getSectorName() + (this.getSector().getSectorId());
    }

    // public int getSectorID() {
    //     return sectorID;
    // }

    // public void setSectorID(int sectorID) {
    //     this.sectorID = sectorID;
    // }


    // public int getSubSectorID() {
    //     return subSectorID;
    // }

    // public void setSubSectorID(int subSectorID) {
    //     this.subSectorID = subSectorID;
    // }

    public Subsector getSubsector() {
        return subsector;
    }

    public void setSubsector(Subsector subsector) {
        this.subsector = subsector;
    }

    public String getSubSectorName() {
        return this.getSubsector().getSubsectorName();
    }

    public BigDecimal getMarketCap() {
        return marketCap;
    }

    public void setMarketCap(BigDecimal marketCap) {
        this.marketCap = marketCap;
    }

    public BigDecimal getCurrentRatio() {
        return currentRatio;
    }

    public void setCurrentRatio(BigDecimal currentRatio) {
        this.currentRatio = currentRatio;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        StockFundamentals that = (StockFundamentals) o;
        return Objects.equals(tickerSymbol, that.tickerSymbol);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(tickerSymbol);
    }

    @Override
    public String toString() {
        return "StockFundamentals{" +
                "tickerSymbol='" + tickerSymbol + '\'' +
                ", sector=" + sector +
                ", subsector=" + subsector +
                ", marketCap=" + marketCap +
                ", currentRatio=" + currentRatio +
                '}';
    }

    @Override
    public int compareTo(StockFundamentals o) {
        return this.tickerSymbol.compareTo(o.getTickerSymbol());
    }
}
