package io.endeavour.stocks.controller;

import io.endeavour.stocks.entity.stocks.Sector;
import io.endeavour.stocks.entity.stocks.StockFundamentals;
import io.endeavour.stocks.entity.stocks.StocksPriceHistory;
import io.endeavour.stocks.request.PriceHistoryRequestVO;
import io.endeavour.stocks.request.SpecificPriceHistoryVO;
import io.endeavour.stocks.service.MarketAnalyticsService;
import io.endeavour.stocks.vo.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping(value = "/stocks")
public class StocksController {

    // Define a LOGGER instance by passing your current class name
    private static final Logger LOGGER = LoggerFactory.getLogger(StocksController.class);

    @Autowired
    MarketAnalyticsService marketAnalyticsService;

    @GetMapping(value = "/getSingleStockPriceHistory/{tickerSymbol}")
    public List<StockPriceHistoryVO> getSingleStockPriceHistory(
            @PathVariable(value = "tickerSymbol") String tickerSymbol,
            @RequestParam(value = "fromDate") @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate fromDate,
            @RequestParam(value = "toDate") @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate toDate,
            @RequestParam(value = "sortColumn", required = false) Optional<String> sortColumn,
            @RequestParam(value = "sortOrder", required = false) Optional<String> sortOrder
    ) {
        // StockPriceHistoryVO stockPriceHistoryVO = new StockPriceHistoryVO(tickerSymbol, tradingDate);
        // stockPriceHistoryVO.setOpenPrice(new BigDecimal("100.89"));
        // stockPriceHistoryVO.setHighPrice(new BigDecimal("101.96"));
        // stockPriceHistoryVO.setLowPrice(new BigDecimal("0"));
        // stockPriceHistoryVO.setClosePrice(new BigDecimal("0"));
        // return stockPriceHistoryVO;

        if (fromDate.isAfter(toDate)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "fromDate cannot be greater then toDate");
        }

        List<StockPriceHistoryVO> singlePriceHistoryList = marketAnalyticsService.getSinglePriceHistory(tickerSymbol, fromDate, toDate, sortColumn, sortOrder);

        // Checking response from lower layers before sending out
        if(singlePriceHistoryList != null || singlePriceHistoryList.isEmpty()) {
            LOGGER.error("No price history data returned from the database for Ticker Symbol {}, fromDate {}, toDate {}", tickerSymbol, fromDate, toDate);
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Could not find price history for given stock "+tickerSymbol+", between "+fromDate+" and "+toDate);
        }

        LOGGER.info("Retrieved {} stock price history records for ticker {} in the date range {} {}", singlePriceHistoryList.size(), tickerSymbol, fromDate, toDate);
        return singlePriceHistoryList;
    }

    /**
     * This method gets a List of Ticker Symbols, a date range as fromDate and toDate and returns stock price history
     * for all the tickers in the given data range
     *
     * @return
     */
    @PostMapping(value = "/getMultipleStockPriceHistory")
    public List<StockPriceHistoryVO> getMultiplePriceHistory(@RequestBody PriceHistoryRequestVO priceHistoryRequestVO) {
        LOGGER.info("Input List of Tickers: {}, fromDate: {}, toDate: {}", priceHistoryRequestVO.getTickersList(), priceHistoryRequestVO.getFromDate(), priceHistoryRequestVO.getToDate());

        System.out.println("Input List of Tickers: " + priceHistoryRequestVO.getTickersList() + ", fromDate: " + priceHistoryRequestVO.getFromDate() + ", toDate: " + priceHistoryRequestVO.getToDate());

        if (priceHistoryRequestVO.getFromDate().isAfter(priceHistoryRequestVO.getToDate())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "fromDate cannot be greater then toDate");
        }

        return marketAnalyticsService.getMultiplePriceHistory(priceHistoryRequestVO.getTickersList(),
                priceHistoryRequestVO.getFromDate(),
                priceHistoryRequestVO.getToDate()
        );
    }

    @GetMapping(value = "/getAllStockFundamentalsWithNames")
    public List<StockFundamentalsWithNameVO> getAllStockFundamentalsWithNames() {
        List<StockFundamentalsWithNameVO> allStockFundamentalsWithNames = marketAnalyticsService.getAllStockFundamentalsWithNames();

        if(allStockFundamentalsWithNames.isEmpty()) {
            LOGGER.error("No stock fundamentals data returned from the database");
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No Stock Fundamentals found in the DB");
        }

        LOGGER.info("Retrieved {} stock fundamentals records from the database", allStockFundamentalsWithNames.size());
        return allStockFundamentalsWithNames;
    }

    @GetMapping(value = "/getAllStockFundamentalsJPA")
    public List<StockFundamentals> getAllStockFundamentalsJPA() {
        return marketAnalyticsService.getAllStockFundamentalsJPA();
    }

    @GetMapping(value = "/getAllStocks")
    public List<Sector> getAllStocks() {
        return marketAnalyticsService.getAllStocks();
    }

    @GetMapping(value = "/getStockFundamentalsForSector/{sectorId}")
    public List<StockFundamentals> getStockFundamentalsForSector(@PathVariable(name = "sectorId") int sectorId) {
        return marketAnalyticsService.getStockFundamentalsForSector(sectorId);
    }

    @PostMapping("/getSpecificStocksPriceHistory")
    public ResponseEntity<StocksPriceHistory> getSpecificStocksPriceHistory(@RequestBody SpecificPriceHistoryVO requestVO) {
        Optional<StocksPriceHistory> priceHistoryOptional =
                marketAnalyticsService.getSpecificStocksPriceHistory(requestVO.getTickerSymbol(), requestVO.getTradingDate());

        if(priceHistoryOptional.isPresent()) {
            return ResponseEntity.of(priceHistoryOptional);
        } else {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, String.format("Could not find price history for %s", requestVO));
        }
    }

    @GetMapping("/getTopStockForEachSector")
    public List<TopStockBySectorVO> getTopStockForEachSector() {
        List<TopStockBySectorVO> topStockForEachSectorList = marketAnalyticsService.getTopStockForEachSector();
        topStockForEachSectorList.sort(Comparator.comparing(TopStockBySectorVO::getSectorName));
        return topStockForEachSectorList;
    }

    @GetMapping("/getTop3StockForEachSector")
    public List<SectorWithTop3StocksVO> getTop3StockForEachSector() {
        return marketAnalyticsService.getTop3StockForEachSector();
    }

    @GetMapping("/stock-fundamentals-price-history/{tickerSymbol}/{fromDate}/{toDate}")
    public FundamentalsPriceHistoryResponseVO getFundamentalsPriceHistory(
            @PathVariable(name = "fromDate") @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @PathVariable(name = "toDate") @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate,
            @PathVariable(name = "tickerSymbol") String tickerSymbol) {
        return marketAnalyticsService.getFundamentalsPriceHistory(startDate, endDate, tickerSymbol);
    }

    @GetMapping("/getTopNStocksNativeSQL/{n}")
    public List<StockFundamentals> getTopNStocksNativeSQL(@PathVariable(name = "n") int limitValue) {
        return marketAnalyticsService.getTopNStocksNativeSQL(limitValue);
    }

    @GetMapping("/getTopNStocksJPQL")
    public List<StockFundamentals> getTopNStocksJPQL(@RequestParam(name = "n") int limitValue) {
        return marketAnalyticsService.getTopNStocksJPQL(limitValue);
    }

    @GetMapping("/getTopNStocksCriteriaAPI")
    public List<StockFundamentals> getTopNStocksCriteriaAPI(@RequestParam(name = "n") int limitValue) {
        return marketAnalyticsService.getTopNStocksCriteriaAPI(limitValue);
    }

    @GetMapping("/getNonNullCurrentRatioStocks")
    public List<StockFundamentals> getNonNullCurrentRatioStocks() {
        return marketAnalyticsService.getNonNullCurrentRatioStocks();
    }

    @ExceptionHandler({IllegalStateException.class, NullPointerException.class})
    public ResponseEntity<?> exceptionHandlerMethod(Throwable e) {
        return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
    }
}
