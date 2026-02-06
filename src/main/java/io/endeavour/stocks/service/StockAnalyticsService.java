package io.endeavour.stocks.service;

import io.endeavour.stocks.dao.StockAnalyticsDAO;
import io.endeavour.stocks.vo.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collector;
import java.util.stream.Collectors;

@Service
public class StockAnalyticsService {

    private final StockAnalyticsDAO stockAnalyticsDAO;

    @Autowired
    public StockAnalyticsService(StockAnalyticsDAO stockAnalyticsDAO) {
        this.stockAnalyticsDAO = stockAnalyticsDAO;
    }

    public StateVolumeInsightVO getHighestTradingVolumeForGivenStateAndTradingDate(String state, LocalDate tradingDate) {
        List<StateVolumeInsightVO> stateVolumeInsightVOList = stockAnalyticsDAO.getAllStockPriceHistoryWithCompanyLocationsForGivenStateAndTradingDate(state, tradingDate);

        Optional<StateVolumeInsightVO> maxStateVolumeInsightVO = stateVolumeInsightVOList.stream()
                .max(Comparator.comparing(StateVolumeInsightVO::getTotalVolume));

        return maxStateVolumeInsightVO.orElse(null);
    }

    public CityPriceSummaryVO getAvgOPAvgCPForGivenCityAndDate(String city, LocalDate tradingDate) {
        List<CityPriceSummaryVO> cityPriceVOList = stockAnalyticsDAO.getAvgOPAvgCPForGivenCityAndDate(city, tradingDate);

        BigDecimal recordCount = new BigDecimal(cityPriceVOList.size());
        CityPriceSummaryVO cityPriceVOSum = cityPriceVOList.stream()
                .reduce(
                        new CityPriceSummaryVO(BigDecimal.ZERO, BigDecimal.ZERO),
                        (cityPriceVO1, cityPriceVO2) -> new CityPriceSummaryVO(
                                cityPriceVO1.getOpenPrice().add(cityPriceVO2.getOpenPrice()),
                                cityPriceVO1.getClosePrice().add(cityPriceVO2.getClosePrice())
                        )
                );
        return new CityPriceSummaryVO(cityPriceVOSum.getOpenPrice().divide(recordCount, RoundingMode.HALF_UP), cityPriceVOSum.getClosePrice().divide(recordCount, RoundingMode.HALF_UP));
    }

    public TopGainerVO getTopGainingStock(String state, LocalDate tradingDate) {
        List<TopGainerVO> gainerVOList = stockAnalyticsDAO.getAllStockGainsForGivenStateAndDate(state, tradingDate);
        Optional<TopGainerVO> topGainerVOOptional = gainerVOList.stream()
                .max(Comparator.comparing(TopGainerVO::getGainAmount));
        return topGainerVOOptional.orElse(null);
    }

    public StatePriceRangeVO getMinLPMaxHPForGivenStateAndDate(String state, LocalDate tradingDate) {
        List<StatePriceRangeVO> tickerPriceRangeVOList = stockAnalyticsDAO.getAllLPAndHPForGivenStateAndDate(state, tradingDate);

        Optional<BigDecimal> minLowPriceOptional = tickerPriceRangeVOList.stream()
                .map(StatePriceRangeVO::getLowPrice)
                .min(BigDecimal::compareTo);

        Optional<BigDecimal> maxHighPriceOptional = tickerPriceRangeVOList.stream()
                .map(StatePriceRangeVO::getHighPrice)
                .max(BigDecimal::compareTo);

        return new StatePriceRangeVO(minLowPriceOptional.orElse(null), maxHighPriceOptional.orElse(null));
    }

    public StateVolumeSummaryVO getTotalTradingVolumeGivenStateAndDate(String state, LocalDate tradingDate) {
        List<StateVolumeSummaryVO> stockVolumeVOList = stockAnalyticsDAO.getStockTradingVolumeGivenStateAndDate(state, tradingDate);
        return stockVolumeVOList.stream()
                .reduce(
                    new StateVolumeSummaryVO(BigDecimal.ZERO),
                    StateVolumeSummaryVO::add
                );
    }

    public StateStockCountVO getTradedStockCountForGivenStateAndDate(String state, LocalDate tradingDate) {
        return stockAnalyticsDAO.getTradedStockCountForGivenStateAndDate(state, tradingDate);
    }

    public List<CityPriceInsightVO> getAvgCPByCityGivenStateAndDate(String state, LocalDate tradingDate) {
        List<CityPriceInsightVO> cityPriceInsightVOList = stockAnalyticsDAO.getAllCPByCityGivenStateAndDate(state, tradingDate);

        Map<String, BigDecimal> cityAvgCPMap = cityPriceInsightVOList.stream()
                .collect(
                        Collectors.toMap(
                                CityPriceInsightVO::getCity,
                                CityPriceInsightVO::getClosePrice,
                                BigDecimal::add
                        )
                );

        return cityAvgCPMap.entrySet().stream()
                .map(cityAvgCPEntry -> new CityPriceInsightVO(cityAvgCPEntry.getKey(), cityAvgCPEntry.getValue()))
                .sorted(Comparator.comparing(CityPriceInsightVO::getClosePrice).reversed())
                .toList();
    }
}
