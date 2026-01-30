package io.endeavour.stocks.controller;

import io.endeavour.stocks.request.PriceHistoryRequestVO;
import io.endeavour.stocks.service.MarketAnalyticsService;
import io.endeavour.stocks.vo.StockPriceHistoryVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping(value = "/stocks")
public class StocksController {

    @Autowired
    MarketAnalyticsService marketAnalyticsService;

    @GetMapping(value = "/getSingleStockPriceHistory/{tickerSymbol}")
    public List<StockPriceHistoryVO> getSingleStockPriceHistory(@PathVariable(value = "tickerSymbol") String tickerSymbol,
                                                                @RequestParam(value = "tradingDate") @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate tradingDate){
//        StockPriceHistoryVO stockPriceHistoryVO = new StockPriceHistoryVO(tickerSymbol, tradingDate);
//        stockPriceHistoryVO.setOpenPrice(new BigDecimal("100.89"));
//        stockPriceHistoryVO.setClosePrice(new BigDecimal("101.96"));
//        stockPriceHistoryVO.setLowPrice(new BigDecimal("99.81"));
//        stockPriceHistoryVO.setHighPrice(new BigDecimal("102.13"));
//        return stockPriceHistoryVO;

        return marketAnalyticsService.getSinglePriceHistory(tickerSymbol, tradingDate);
    }

    /**
     * This method gets a List of Ticker Symbols, a date range as fromDate and toDate and returns stock price history
     * for all the tickers in the given data range
     * @return
     */
    @PostMapping(value = "/getMultipleStockPriceHistory")
    public List<StockPriceHistoryVO> getMultiplePriceHistory(@RequestBody PriceHistoryRequestVO priceHistoryRequestVO){
        return marketAnalyticsService.getMultiplePriceHistory(priceHistoryRequestVO.getTickersList(),
                priceHistoryRequestVO.getFromDate(),
                priceHistoryRequestVO.getToDate());
    }

}
