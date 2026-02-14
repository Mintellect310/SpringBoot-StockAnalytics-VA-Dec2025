package io.endeavour.stocks.entity.stocks;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.endeavour.stocks.vo.Top3StockBySectorVO;
import io.endeavour.stocks.vo.TopStockBySectorVO;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * This entity class maps to the <code>endeavour.stock_fundamentals</code> table in the database
 */
@Entity
@Table(name = "stock_fundamentals", schema = "endeavour")
@Schema(name = "StockFundamentals", description = "Represents a unique stock and its key financial parameters")
// Annotation gives a name identifier to the query, contains the actual SQL query and a reference to a RowMapper equivalent
// Horrible equivalent to a RowMapper
@NamedNativeQuery(name = "StockFundamentals.TopStockBySector", query = """
            with sector_toprank as (
                select
                    sf.ticker_symbol,
                    sl2.ticker_name,
                    sf.market_cap,
                    sf.sector_id,
                    sl.sector_name,
                    rank() over (partition by sf.sector_id order by sf.market_cap desc) as sector_top_rank
                from
                    endeavour.stock_fundamentals sf
                    join endeavour.sector_lookup sl on sf.sector_id = sl.sector_id\s
                    join endeavour.stocks_lookup sl2 on sf.ticker_symbol = sl2.ticker_symbol
            )
            select
                st.sector_id,
                st.sector_name,
                st.ticker_symbol,
                st.ticker_name,
                st.market_cap
            from
                sector_toprank st
            where
                st.sector_top_rank = 1
        """, resultSetMapping = "StockFundamentals.TopStockBySectorMapping")
@SqlResultSetMapping(
        name = "StockFundamentals.TopStockBySectorMapping",
        classes = @ConstructorResult(
                targetClass = TopStockBySectorVO.class,
                columns = {
                        @ColumnResult(name = "sector_id", type = Integer.class),
                        @ColumnResult(name = "sector_name", type = String.class),
                        @ColumnResult(name = "ticker_symbol", type = String.class),
                        @ColumnResult(name = "ticker_name", type = String.class),
                        @ColumnResult(name = "market_cap", type = BigDecimal.class)
                }
        )
)
// Assignment: Write an API that gives the Top 3 stocks by market cap for each sector of the economy
@NamedNativeQuery(
        name = "StockFundamentals.Top3StockBySector",
        query = """
                    with sector_toprank as (
                        select
                            sf.ticker_symbol,
                            sl2.ticker_name,
                            sf.market_cap,
                            sf.sector_id,
                            sl.sector_name,
                            rank() over (partition by sf.sector_id order by sf.market_cap desc) as sector_top_rank
                        from
                            endeavour.stock_fundamentals sf
                            join endeavour.sector_lookup sl on sf.sector_id = sl.sector_id\s
                            join endeavour.stocks_lookup sl2 on sf.ticker_symbol = sl2.ticker_symbol
                    )
                    select
                        st.sector_id,
                        st.sector_name,
                        st.ticker_symbol,
                        st.ticker_name,
                        st.market_cap,
                        st.sector_top_rank
                    from
                        sector_toprank st
                    where
                        st.sector_top_rank <= 3
                """, resultSetMapping = "StockFundamentals.Top3StockBySectorMapping")
@SqlResultSetMapping(
        name = "StockFundamentals.Top3StockBySectorMapping",
        classes = @ConstructorResult(
                targetClass = Top3StockBySectorVO.class,
                columns = {
                        @ColumnResult(name = "sector_id", type = Integer.class),
                        @ColumnResult(name = "sector_name", type = String.class),
                        @ColumnResult(name = "ticker_symbol", type = String.class),
                        @ColumnResult(name = "ticker_name", type = String.class),
                        @ColumnResult(name = "market_cap", type = BigDecimal.class),
                        @ColumnResult(name = "sector_top_rank", type = Integer.class)
                }
        )
)
public class StockFundamentals implements Comparable<StockFundamentals> {
    @Column(name = "ticker_symbol")
    @Id
    @Schema(name = "Ticker Symbol", description = "Unique symbol that represents a company and its Stock in the Equity Stock Market", example = "AMD")
    private String tickerSymbol;

    @OneToOne
    @PrimaryKeyJoinColumn
    @JsonIgnore
    private Stock stock;

    @Schema(name = "Ticker Name", description = "Name of the company", example = "Advanced Micro Devices Inc.")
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
    @Schema(name = "Market Cap",
            description = "Represents the dollar amount of the Market Capitalization of the company. The higher the value, more valuable the company to investors",
            example = "350845316945")
    private BigDecimal marketCap;

    @Column(name = "current_ratio")
    @Schema(name = "Current Ratio",
            description = "Value that represents the ratio of short term assets to liabilities. Shows if a company can meet its short term obligations",
            example = "2.34")
    private BigDecimal currentRatio;

    // This field is not tied to any column or table in the database
    @Transient
    @Schema(name = "Cumulative Return",
            description = "Represents a multiplication factor of the Stock growth or crash, to access Stock performance. >1 represents growth, while <1 represents crash",
            example = "1.76")
    private BigDecimal cumulativeReturn;

    public BigDecimal getCumulativeReturn() {
        return cumulativeReturn;
    }

    public void setCumulativeReturn(BigDecimal cumulativeReturn) {
        this.cumulativeReturn = cumulativeReturn;
    }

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
    @Schema(name = "Sector Name", description = "Name of the sector to which this stock belongs", example = "Technology")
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

    @Schema(name = "SubSector Name", description = "Name of the Sub Sector to which this stock belongs", example = "Semiconductors")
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
