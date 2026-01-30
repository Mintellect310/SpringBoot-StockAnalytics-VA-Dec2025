package io.endeavour.stocks.service;

import io.endeavour.stocks.dao.PriceHistoryDAO;
import io.endeavour.stocks.vo.StockPriceHistoryVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class MarketAnalyticsService {
    @Autowired // by type
    PriceHistoryDAO priceHistoryDAO;

    // @Autowired // Constructor Autowiring
    // public MarketAnalyticsService(PriceHistoryDAO priceHistoryDAO) {
    //     this.priceHistoryDAO = priceHistoryDAO;
    // }

    public List<StockPriceHistoryVO> getSinglePriceHistory(String tickerSymbol, LocalDate tradingDate) {
        return priceHistoryDAO.getSingleStockPriceHistory(tickerSymbol, tradingDate);
    }

    public List<StockPriceHistoryVO> getMultiplePriceHistory(List<String> tickersList, LocalDate fromDate, LocalDate toDate) {
        return priceHistoryDAO.getMultiplePriceHistory(tickersList, fromDate, toDate);
    }
}
