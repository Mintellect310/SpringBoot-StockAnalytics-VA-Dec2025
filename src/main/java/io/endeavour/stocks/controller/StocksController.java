package io.endeavour.stocks.controller;

import io.endeavour.stocks.entity.stocks.Sector;
import io.endeavour.stocks.entity.stocks.StockFundamentals;
import io.endeavour.stocks.entity.stocks.StocksPriceHistory;
import io.endeavour.stocks.request.PriceHistoryRequestVO;
import io.endeavour.stocks.request.SpecificPriceHistoryVO;
import io.endeavour.stocks.request.TopPerformingStocksRequestVO;
import io.endeavour.stocks.service.MarketAnalyticsService;
import io.endeavour.stocks.validation.PriceHistoryValidator;
import io.endeavour.stocks.validation.SpecificPriceHistoryValidator;
import io.endeavour.stocks.validation.TopPerformingStocksValidator;
import io.endeavour.stocks.vo.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping(value = "/stocks")
@Tag(name = "Eureka Stocks API", description = "API that gives interesting insights into the US Stock Market")
public class StocksController {

    //Define a LOGGER instance by passing your current class name
    private static final Logger LOGGER = LoggerFactory.getLogger(StocksController.class);

    @Autowired
    MarketAnalyticsService marketAnalyticsService;

    @Autowired
    PriceHistoryValidator priceHistoryValidator;

    @Autowired
    SpecificPriceHistoryValidator specificPriceHistoryValidator;

    @Autowired
    TopPerformingStocksValidator topPerformingStocksValidator;

    /**
     * Opening up layer 2 for @Valid Request VO's priceHistoryRequestVO and fundamentalPriceHistoryRequestVO and their
     * corresponding endpoints
     * @param binder
     */
    @InitBinder(value = {"priceHistoryRequestVO","fundamentalPriceHistoryRequestVO"})
    protected void bindValidator(WebDataBinder binder){
        binder.addValidators(priceHistoryValidator);
    }

    /**
     * Opening up layer 2 for all specificPriceHistoryRequestVO Request VO's and its endpoint
     * @param binder
     */
    @InitBinder(value = {"specificPriceHistoryRequestVO"})
    protected void anotherBinder(WebDataBinder binder){
        binder.addValidators(specificPriceHistoryValidator);
    }

    @InitBinder(value = {"topPerformingStocksRequestVO"})
    protected void yetAnotherBinder(WebDataBinder binder) {
        binder.addValidators(topPerformingStocksValidator);
    }

    @GetMapping(value = "/getSingleStockPriceHistory/{tickerSymbol}")
    public List<StockPriceHistoryVO> getSingleStockPriceHistory(@PathVariable(value = "tickerSymbol") String tickerSymbol,
                                                                @RequestParam(value = "fromDate") @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate fromDate,
                                                                @RequestParam(value = "toDate") @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate toDate,
                                                                @RequestParam(value = "sortColumn", required = true) Optional<String> sortColumn,
                                                                @RequestParam(value = "sortOrder",required = true) Optional<String> sortOrder)
    {
        //Input parameters validation
        if(fromDate.isAfter(toDate)){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "fromDate cannot be greater than toDate");
        }

        List<StockPriceHistoryVO> singlePriceHistoryList = marketAnalyticsService.getSinglePriceHistory
                (tickerSymbol, fromDate, toDate, sortColumn, sortOrder);

        //Checking the response from lower layers before sending out
        if(singlePriceHistoryList==null || singlePriceHistoryList.isEmpty()){
            LOGGER.error("No Price History data returned from the database for Ticker Symbol {}, fromdate {}, toDate {}",
                    tickerSymbol, fromDate, toDate);
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Could not find Price History for given Stock "+tickerSymbol+
                    ", fromDate "+fromDate+", toDate "+toDate);
        }
        LOGGER.info("Retrieved {} stock Price History records for ticker {} in the date range {} {}",
                singlePriceHistoryList.size(), tickerSymbol, fromDate, toDate);
        return singlePriceHistoryList;
    }

    /**
     * This method gets a List of Ticker Symbols, a date range as fromDate and toDate and returns stock price history
     * for all the tickers in the given data range
     *
     * @return
     */
    @PostMapping(value = "/getMultipleStockPriceHistory")
    public List<StockPriceHistoryVO> getMultiplePriceHistory(@Valid @RequestBody PriceHistoryRequestVO priceHistoryRequestVO){
//        LOGGER.debug("Entered method getMultiplePriceHistory in {}", getClass());
        LOGGER.info("Input List of tickers : {}, fromDate : {}, toDate: {}", priceHistoryRequestVO.getTickersList(),
                priceHistoryRequestVO.getFromDate(), priceHistoryRequestVO.getToDate());
        System.out.println("Input List of tickers : "+priceHistoryRequestVO.getTickersList()+", fromDate : "+priceHistoryRequestVO.getFromDate()+
                ", toDate : "+priceHistoryRequestVO.getToDate());

        if(priceHistoryRequestVO.getFromDate().isAfter(priceHistoryRequestVO.getToDate())){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "fromDate cannot be greater than toDate");
        }

        return marketAnalyticsService.getMultiplePriceHistory(priceHistoryRequestVO.getTickersList(),
                priceHistoryRequestVO.getFromDate(),
                priceHistoryRequestVO.getToDate());
    }

    /**
     * Web Method that gets all StockFundamentals data with names
     * @return
     */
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
    public List<StockFundamentals> getAllStockFundamentalsJPA(){
        return marketAnalyticsService.getAllStockFundamentalsJPA();
    }

    @GetMapping(value = "/getAllStocks")
    public List<Sector> getAllStocks() {
        return marketAnalyticsService.getAllStocks();
    }

    @GetMapping(value = "/getStockFundamentalsForSector")
    public List<StockFundamentals> getStockFundamentalsForSector(@RequestParam(value = "sectorID") int sectorID){
        return marketAnalyticsService.getStockFundamentalsForSector(sectorID);
    }

    @PostMapping(value = "/getSpecificStockPriceHistory")
    public ResponseEntity<StocksPriceHistory> getSpecificStockPriceHistory(@Valid @RequestBody SpecificPriceHistoryVO specificPriceHistoryVO){
        return ResponseEntity.of(
                marketAnalyticsService.getSpecificStocksPriceHistory(specificPriceHistoryVO.getTickerSymbol(),
                        specificPriceHistoryVO.getTradingDate()));
    }

    @GetMapping(value = "/getTopStockForEachSector")
    public List<TopStockBySectorVO> getTopStockForEachSector(){
        return marketAnalyticsService.getTopStockForEachSector();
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

    @GetMapping(value = "/getTopNStocksNativeSQL/{limit}")
    public List<StockFundamentals> getTopNStocksNativeSQL(@PathVariable(value = "limit") int num){
        return marketAnalyticsService.getTopNStocksNativeSQL(num);
    }

    @GetMapping(value = "/getTopNStocksJPQL/{limit}")
    public List<StockFundamentals> getTopNStocksJPQL(@PathVariable(value = "limit") int num){
        return marketAnalyticsService.getTopNStocksJPQL(num);
    }

    @GetMapping("/getTopNStocksCriteriaAPI")
    public List<StockFundamentals> getTopNStocksCriteriaAPI(@RequestParam(name = "n") int limitValue) {
        return marketAnalyticsService.getTopNStocksCriteriaAPI(limitValue);
    }

    @GetMapping(value = "/getNonNullCurrentRatioStocks")
    public List<StockFundamentals> getNonNullCurrentRatioStocks(){
        return marketAnalyticsService.getNonNullCurrentRatioStocks();
    }

    @PostMapping("/getTopNPerformingStocks")
    @Operation(method = "getTopNPerformingStocks",
    description = "Returns the top N best performing stocks in the entire marker by cumulative return for the given " +
            "time period")
    public List<StockFundamentals> getTopNPerformingStocks(@RequestBody @Valid TopPerformingStocksRequestVO topPerformingStocksRequestVO) {
        return marketAnalyticsService.getTopNPerformingStocks(
                topPerformingStocksRequestVO.getFromDate(),
                topPerformingStocksRequestVO.getToDate(),
                topPerformingStocksRequestVO.getLimit()
        );
    }

    @GetMapping("/getTop5PerformingStocksBySubsector")
    public List<SubsectorTop5StocksVO> getTop5PerformingStocksBySubsector() {
        return marketAnalyticsService.getTop5PerformingStocksBySubsector();
    }

    @GetMapping("/getTopPerformingStocksEachSubSector/{fromDate}/{toDate}")
    public List<SubsectorTop5StocksVO> getTopPerformingStocksEachSubSector(@PathVariable LocalDate fromDate,
                                                                           @PathVariable LocalDate toDate) {
        return marketAnalyticsService.getTopPerformingStocksEachSubSector(fromDate, toDate);
    }

    /**
     * Exception handler method that captures 2 kinds of exceptions thrown anywhere in the code
     * In this example, IllegalStateException and NullPointerException are captured and a
     * Http Status code 400 for Bad Request is sent back
     * @param e
     * @return
     */
    @ExceptionHandler({IllegalStateException.class, NullPointerException.class})
    public ResponseEntity<?> exceptionHandlerMethod(Throwable e){
        return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
    }

}
