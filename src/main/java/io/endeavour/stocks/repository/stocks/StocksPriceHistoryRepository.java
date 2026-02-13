package io.endeavour.stocks.repository.stocks;

import io.endeavour.stocks.entity.stocks.StocksPriceHistory;
import io.endeavour.stocks.entity.stocks.StocksPriceHistoryPK;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;

public interface StocksPriceHistoryRepository extends JpaRepository<StocksPriceHistory, StocksPriceHistoryPK> {
    List<StocksPriceHistory> findStocksPriceHistoriesByTradingDateBetween(LocalDate fromDate, LocalDate toDate);

    @Query(value = """
        select
              max(sph.tradingDate)
        from
              StocksPriceHistory sph
        """)
    public LocalDate getMaxTradingDate_tradingDate();

    @Query(value = """
            select
            min(sph.trading_date)
            from
            endeavour.stocks_price_history sph""", nativeQuery = true)
    public LocalDate getMinTradingDate_tradingDate();

}
