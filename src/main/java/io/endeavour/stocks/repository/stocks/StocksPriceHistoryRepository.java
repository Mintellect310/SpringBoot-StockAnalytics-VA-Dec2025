package io.endeavour.stocks.repository.stocks;

import io.endeavour.stocks.entity.stocks.StocksPriceHistory;
import io.endeavour.stocks.entity.stocks.StocksPriceHistoryPK;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface StocksPriceHistoryRepository extends JpaRepository<StocksPriceHistory, StocksPriceHistoryPK> {
    List<StocksPriceHistory> findStocksPriceHistoriesByTradingDateBetween(LocalDate fromDate, LocalDate toDate);
}
