package io.endeavour.stocks.dao;

import io.endeavour.stocks.vo.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.ResultSetExtractor;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Component;

import java.sql.Date;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class StockAnalyticsDAO {

    private final NamedParameterJdbcTemplate namedParamJdbcTemplate;

    @Autowired
    public StockAnalyticsDAO(NamedParameterJdbcTemplate namedParamJdbcTemplate) {
        this.namedParamJdbcTemplate = namedParamJdbcTemplate;
    }


    public List<StateVolumeInsightVO> getAllStockPriceHistoryWithCompanyLocationsForGivenStateAndTradingDate(String state, LocalDate tradingDate) {
        String query = """
                select
                    sph.ticker_symbol,
                    sph.volume
                from
                    endeavour.stocks_price_history sph
                    join endeavour.company_locations cl on cl.ticker_symbol = sph.ticker_symbol
                where
                    cl.state = (:state)
                    and sph.trading_date = (:trading_date)
                """;

        Map<String, Object> paramMap = new HashMap<>();
        paramMap.put("state", state);
        paramMap.put("trading_date", Date.valueOf(tradingDate));
        List<StateVolumeInsightVO> stateVolumeInsightVOList = namedParamJdbcTemplate.query(
                query,
                paramMap,
                (resultSet, rowNum) -> new StateVolumeInsightVO(
                        resultSet.getString("ticker_symbol"),
                        resultSet.getBigDecimal("volume")
                )
        );

        return stateVolumeInsightVOList;
    }


    public List<CityPriceSummaryVO> getAvgOPAvgCPForGivenCityAndDate(String city, LocalDate tradingDate) {
        String query = """
                select
                    *
                from
                    endeavour.stocks_price_history sph
                join endeavour.company_locations cl on sph.ticker_symbol = cl.ticker_symbol
                where
                    cl.city = (:city)
                and sph.trading_date = (:trading_date)
                """;

        Map<String, Object> paramMap = new HashMap<>();
        paramMap.put("city", city);
        paramMap.put("trading_date", tradingDate);

        List<CityPriceSummaryVO> cityPriceVOList = namedParamJdbcTemplate.query(query, paramMap, (resultSet, rowNum) -> {
            return new CityPriceSummaryVO(
                    resultSet.getBigDecimal("open_price"),
                    resultSet.getBigDecimal("close_price")
            );
        });
        return cityPriceVOList;
    }


    public List<TopGainerVO> getAllStockGainsForGivenStateAndDate(String state, LocalDate tradingDate) {
        String query = """
                select
                    sph.ticker_symbol,
                    sph.open_price,
                    sph.close_price
                from
                    endeavour.stocks_price_history sph
                join endeavour.company_locations cl on sph.ticker_symbol = cl.ticker_symbol
                where
                    cl.state = (:state)
                and sph.trading_date = (:trading_date)
                """;

        Map<String, Object> paramMap = new HashMap<>();
        paramMap.put("state", state);
        paramMap.put("trading_date", tradingDate);

        List<TopGainerVO> gainerVOList = namedParamJdbcTemplate.query(query, paramMap, (resultSet, rowNum) -> {
            return new TopGainerVO(
                    resultSet.getString("ticker_symbol"),
                    resultSet.getBigDecimal("open_price"),
                    resultSet.getBigDecimal("close_price")
            );
        });

        return gainerVOList;
    }

    public List<StatePriceRangeVO> getAllLPAndHPForGivenStateAndDate(String state, LocalDate tradingDate) {
        String query = """
                select
                    sph.low_price,
                    sph.high_price
                from
                    endeavour.stocks_price_history sph
                join endeavour.company_locations cl on sph.ticker_symbol = cl.ticker_symbol
                where
                    cl.state = (:state)
                and sph.trading_date = (:trading_date)
                """;

        Map<String, Object> paramMap = new HashMap<>();
        paramMap.put("state", state);
        paramMap.put("trading_date", Date.valueOf(tradingDate));

        List<StatePriceRangeVO> tickerPriceRangeVOList = namedParamJdbcTemplate.query(query, paramMap, (resultSet, rowNum) -> new StatePriceRangeVO(
                resultSet.getBigDecimal("low_price"),
                resultSet.getBigDecimal("high_price")
        ));

        return tickerPriceRangeVOList;
    }

    public List<StateVolumeSummaryVO> getStockTradingVolumeGivenStateAndDate(String state, LocalDate tradingDate) {
        String query = """
                select
                    sph.volume
                from
                    endeavour.stocks_price_history sph
                        join endeavour.company_locations cl on sph.ticker_symbol = cl.ticker_symbol
                where
                    cl.state = (:state)
                  and sph.trading_date = (:trading_date)""";

        Map<String, Object> paramMap = new HashMap<>();
        paramMap.put("state", state);
        paramMap.put("trading_date", tradingDate);

        return namedParamJdbcTemplate.query(query, paramMap, ((rs, rowNum) -> new StateVolumeSummaryVO(rs.getBigDecimal("volume"))));
    }

    public StateStockCountVO getTradedStockCountForGivenStateAndDate(String state, LocalDate tradingDate) {
        String query = """
                select
                    count(*) as traded_stock_count
                from
                    endeavour.stocks_price_history sph
                        join endeavour.company_locations cl on sph.ticker_symbol = cl.ticker_symbol
                where
                    cl.state = (:state)
                  and sph.trading_date = (:trading_date)""";

        Map<String, Object> paramMap = new HashMap<>();
        paramMap.put("state", state);
        paramMap.put("trading_date", tradingDate);

        List<StateStockCountVO> tradedStockCount = namedParamJdbcTemplate.query(query, paramMap, (rs, rowNum) -> new StateStockCountVO(rs.getInt("traded_stock_count")));
        return tradedStockCount.get(0);
    }

    public List<CityPriceInsightVO> getAllCPByCityGivenStateAndDate(String state, LocalDate tradingDate) {
        String query = """
                select
                    cl.city,
                    sph.close_price
                from
                    endeavour.stocks_price_history sph
                        join endeavour.company_locations cl on sph.ticker_symbol = cl.ticker_symbol
                where
                    cl.state = (:state)
                  and sph.trading_date = (:trading_date)""";

        Map<String, Object> paramMap = new HashMap<>();
        paramMap.put("state", state);
        paramMap.put("trading_date", tradingDate);

        return namedParamJdbcTemplate.query(query, paramMap, (rs, rowNum) -> new CityPriceInsightVO(
                rs.getString("city"),
                rs.getBigDecimal("close_price")
        ));
    }
}
