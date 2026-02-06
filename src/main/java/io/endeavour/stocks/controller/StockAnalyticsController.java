package io.endeavour.stocks.controller;

import io.endeavour.stocks.service.StockAnalyticsService;
import io.endeavour.stocks.vo.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/analytics")
public class StockAnalyticsController {

    private final StockAnalyticsService stockAnalyticsService;

    @Autowired
    public StockAnalyticsController(StockAnalyticsService stockAnalyticsService) {
        this.stockAnalyticsService = stockAnalyticsService;
    }

    @GetMapping("/getHighestTradingVolumeForGivenStateAndTradingDate/{state}/{tradingDate}")
    public StateVolumeInsightVO getHighestTradingVolumeForGivenStateAndTradingDate(
            @PathVariable String state,
            @PathVariable @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate tradingDate) {
        return stockAnalyticsService.getHighestTradingVolumeForGivenStateAndTradingDate(state, tradingDate);
    }

    @GetMapping("/getAvgOPAvgCPForGivenCityAndDate")
    public CityPriceSummaryVO getAvgOPAvgCPForGivenCityAndDate(
            @RequestParam String city,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate tradingDate
    ) {
        return stockAnalyticsService.getAvgOPAvgCPForGivenCityAndDate(city, tradingDate);
    }

    @GetMapping("/getTopGainingStock")
    public TopGainerVO getTopGainingStock(
            @RequestParam String state,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate tradingDate
    ) {
        return stockAnalyticsService.getTopGainingStock(state, tradingDate);
    }

    @GetMapping("/getTotalTradingVolumeGivenStateAndDate")
    public StateVolumeSummaryVO getTotalTradingVolumeGivenStateAndDate(
            @RequestParam String state,
            @RequestParam LocalDate tradingDate
    ) {
        return stockAnalyticsService.getTotalTradingVolumeGivenStateAndDate(state, tradingDate);
    }

    @GetMapping("/getTradedStockCountForGivenStateAndDate")
    public StateStockCountVO getTradedStockCountForGivenStateAndDate(
            @RequestParam String state,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate tradingDate
    ) {
        return stockAnalyticsService.getTradedStockCountForGivenStateAndDate(state, tradingDate);
    }

    @GetMapping("/getMinLPMaxHPForGivenStateAndDate")
    public StatePriceRangeVO getMinLPMaxHPForGivenStateAndDate(
            @RequestParam String state,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate tradingDate
    ) {
        return stockAnalyticsService.getMinLPMaxHPForGivenStateAndDate(state, tradingDate);
    }

    @GetMapping("/getAvgCPByCityGivenStateAndDate")
    public List<CityPriceInsightVO> getAvgCPByCityGivenStateAndDate(
            @RequestParam String state,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate tradingDate
    ) {
        return stockAnalyticsService.getAvgCPByCityGivenStateAndDate(state, tradingDate);
    }
}
