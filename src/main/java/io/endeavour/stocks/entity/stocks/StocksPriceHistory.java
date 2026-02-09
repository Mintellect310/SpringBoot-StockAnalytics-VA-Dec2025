package io.endeavour.stocks.entity.stocks;

import io.endeavour.stocks.vo.FundamentalsPriceHistoryVO;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

@Entity
@Table(name = "stocks_price_history", schema = "endeavour")
@IdClass(value = StocksPriceHistoryPK.class)//Adding this annotation because this table has composite primary key
@NamedNativeQuery(name = "StockPriceHistory.FundamentalPriceHistory", query = """
    select
    	sf.ticker_symbol,
    	sl.ticker_name,
    	sf.market_cap,
    	sf.current_ratio,
    	sph.trading_date,
    	sph.open_price,
    	sph.close_price,
    	sph.high_price,
    	sph.low_price
    from
    	endeavour.stocks_price_history sph
    	join endeavour.stock_fundamentals sf on sf.ticker_symbol = sph.ticker_symbol
    	join endeavour.stocks_lookup sl on sf.ticker_symbol = sl.ticker_symbol
    where
    	sf.ticker_symbol = :tickerSymbol
    	and sph.trading_date between :fromDate and :toDate
""", resultSetMapping = "StockPriceHistory.FundamentalPriceHistoryMapping")
@SqlResultSetMapping(name = "StockPriceHistory.FundamentalPriceHistoryMapping",
                    classes = @ConstructorResult(targetClass = FundamentalsPriceHistoryVO.class,
                                                columns = {
                                                        @ColumnResult(name = "ticker_symbol", type = String.class),
                                                        @ColumnResult(name = "ticker_name", type = String.class),
                                                        @ColumnResult(name = "market_cap", type = BigDecimal.class),
                                                        @ColumnResult(name = "current_ratio", type = Double.class),
                                                        @ColumnResult(name = "trading_date", type = LocalDate.class),
                                                        @ColumnResult(name = "open_price", type = BigDecimal.class),
                                                        @ColumnResult(name = "close_price", type = BigDecimal.class),
                                                        @ColumnResult(name = "high_price", type = BigDecimal.class),
                                                        @ColumnResult(name = "low_price", type = BigDecimal.class),
                                                }))
public class StocksPriceHistory {

    @Column(name = "ticker_symbol")
    @Id
    private String tickerSymbol;

    @Column(name = "trading_date")
    @Id
    private LocalDate tradingDate;

    @Column(name = "open_price")
    private BigDecimal openPrice;

    @Column(name = "close_price")
    private BigDecimal closePrice;

    @Column(name = "high_price")
    private BigDecimal highPrice;

    @Column(name = "low_price")
    private BigDecimal lowPrice;

    public String getTickerSymbol() {
        return tickerSymbol;
    }

    public void setTickerSymbol(String tickerSymbol) {
        this.tickerSymbol = tickerSymbol;
    }

    public LocalDate getTradingDate() {
        return tradingDate;
    }

    public void setTradingDate(LocalDate tradingDate) {
        this.tradingDate = tradingDate;
    }

    public BigDecimal getOpenPrice() {
        return openPrice;
    }

    public void setOpenPrice(BigDecimal openPrice) {
        this.openPrice = openPrice;
    }

    public BigDecimal getClosePrice() {
        return closePrice;
    }

    public void setClosePrice(BigDecimal closePrice) {
        this.closePrice = closePrice;
    }

    public BigDecimal getHighPrice() {
        return highPrice;
    }

    public void setHighPrice(BigDecimal highPrice) {
        this.highPrice = highPrice;
    }

    public BigDecimal getLowPrice() {
        return lowPrice;
    }

    public void setLowPrice(BigDecimal lowPrice) {
        this.lowPrice = lowPrice;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        StocksPriceHistory that = (StocksPriceHistory) o;
        return Objects.equals(getTickerSymbol(), that.getTickerSymbol()) && Objects.equals(getTradingDate(), that.getTradingDate());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getTickerSymbol(), getTradingDate());
    }

    @Override
    public String toString() {
        return "StocksPriceHistory{" +
                "tickerSymbol='" + tickerSymbol + '\'' +
                ", tradingDate=" + tradingDate +
                ", openPrice=" + openPrice +
                ", closePrice=" + closePrice +
                ", highPrice=" + highPrice +
                ", lowPrice=" + lowPrice +
                '}';
    }
}
