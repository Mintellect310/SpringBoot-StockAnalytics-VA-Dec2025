package io.endeavour.stocks.entity.stocks;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.util.Objects;
/**
 * This entity class maps to the Stock Fundamentals table in the database
 */
@Entity
@Table(name = "stock_fundamentals", schema = "endeavour")
public class StockFundamentals implements Comparable<StockFundamentals> {

    @Column(name = "ticker_symbol")
    @Id //Added because ticker_symbol is the primary key for this table
    private String tickerSymbol;

    @OneToOne
    @PrimaryKeyJoinColumn
    @JsonIgnore
    //n+1 problem with ORM Hibernate manifests here
    private Stock stock;

    public Stock getStock() {
        return stock;
    }

    public void setStock(Stock stock) {
        this.stock = stock;
    }

    //    @Column(name = "sector_id")
//    private int sectorID;

    @ManyToOne
    @JoinColumn(name = "sector_id")
    @JsonIgnore
    private Sector sector;

    public Sector getSector() {
        return sector;
    }

    public void setSector(Sector sector) {
        this.sector = sector;
    }

//    @Column(name = "subsector_id")
//    private int subSectorID;

    @ManyToOne
    @JoinColumn(name = "subsector_id")
    @JsonIgnore
    SubSector subSector;

    public SubSector getSubSector() {
        return subSector;
    }

    public void setSubSector(SubSector subSector) {
        this.subSector = subSector;
    }

    @Column(name = "market_cap")
    private BigDecimal marketCap;

    @Column(name = "current_ratio")
    private BigDecimal currentRatio;

    /**
     * Custom getter method to simulate a Join sectorName instance variable is not present,
     * but this getter method makes Jackson library generate it on the JSON side
     * @return
     */
    public String getSectorName(){
        return this.getSector().getSectorName();
    }

    /**
     * Custom getter method to simulate a Join SubSectorName instance variable is not present,
     * but this getter method makes Jackson library generate it on the JSON side
     * @return
     */
    public String getSubSectorName(){
        return this.getSubSector().getSubSectorName();
    }

    /**
     * Custom getter method to simulate a Join to get TickerName instance variable is not present,
     * but this getter method makes Jackson library generate it on the JSON side
     * @return
     */
    public String getTickerName(){
        return this.getStock().getTickerName();
    }

    public String getTickerSymbol() {
        return tickerSymbol;
    }

    public void setTickerSymbol(String tickerSymbol) {
        this.tickerSymbol = tickerSymbol;
    }

    public int getSubSectorID() {
        return this.getSubSector().getSubSectorID();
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
        return Objects.equals(getTickerSymbol(), that.getTickerSymbol());
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(getTickerSymbol());
    }

    @Override
    public String toString() {
        return "StockFundamentals{" +
                "tickerSymbol='" + tickerSymbol + '\'' +
                ", sector=" + sector +
                ", subSector=" + subSector +
                ", marketCap=" + marketCap +
                ", currentRatio=" + currentRatio +
                '}';
    }

    @Override
    public int compareTo(StockFundamentals o) {
        return this.getTickerSymbol().compareTo(o.getTickerSymbol());
    }
}
