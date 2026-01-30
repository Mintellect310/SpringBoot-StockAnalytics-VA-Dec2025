package io.endeavour.stocks.dao;

import io.endeavour.stocks.StockException;
import io.endeavour.stocks.rowmapper.PriceHistoryRowMapper;
import io.endeavour.stocks.vo.StockPriceHistoryVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
public class PriceHistoryDAO {

//    @Autowired
    JdbcTemplate jdbcTemplate;  //This is a class from Spring JDBC framework that we use to get connection and fire queries into the database

    @Autowired
    NamedParameterJdbcTemplate namedParameterJdbcTemplate;

    @Autowired
    public PriceHistoryDAO(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<StockPriceHistoryVO> getSingleStockPriceHistory(String tickerSymbol, LocalDate tradingDate){
        String query = """
                	 select
                	 	sph.ticker_symbol,
                	 	sph.trading_date,
                	 	sph.open_price,
                	 	sph.close_price,
                	 	sph.high_price,
                	 	sph.low_price
                	 from
                	 	endeavour.stocks_price_history sph
                	 where
                	 	sph.ticker_symbol = ?
                	 	and sph.trading_date = ?
                """;
        try{
            //Passing input parameters into an Object array and feed that array into the query method of jdbcTemplate
            Object[] inputParams = new Object[]{tickerSymbol,tradingDate};
            List<StockPriceHistoryVO> priceHistoryList = jdbcTemplate.query(query, inputParams, new PriceHistoryRowMapper());
            return priceHistoryList;
        }catch(Exception e){
            e.printStackTrace();
            throw new StockException(e.getMessage(), e);
        }

    }


    public List<StockPriceHistoryVO> getMultiplePriceHistory(List<String> tickersList, LocalDate fromDate, LocalDate toDate) {
        String query = """
                	 select
                	 	sph.ticker_symbol,
                	 	sph.trading_date,
                	 	sph.open_price,
                	 	sph.close_price,
                	 	sph.high_price,
                	 	sph.low_price
                	 from
                	 	endeavour.stocks_price_history sph
                	 where
                	 	sph.ticker_symbol IN (:stocksList)
                	 	and sph.trading_date between :fromDate and :toDate
                """;
        //This is used to feed values as input parameters to the query
        MapSqlParameterSource mapSqlParameterSource = new MapSqlParameterSource();
        mapSqlParameterSource.addValue("stocksList", tickersList);
        mapSqlParameterSource.addValue("toDate", toDate);
        mapSqlParameterSource.addValue("fromDate", fromDate);

        //RowMapper is a lambda function
        List<StockPriceHistoryVO> priceHistoryList = namedParameterJdbcTemplate.query(query, mapSqlParameterSource,
                (rs, rowNum) -> {
                    StockPriceHistoryVO stockPriceHistoryVO = new StockPriceHistoryVO(
                            rs.getString("ticker_symbol"),
                            rs.getDate("trading_date").toLocalDate()
                    );
                    stockPriceHistoryVO.setOpenPrice(rs.getBigDecimal("open_price"));
                    stockPriceHistoryVO.setClosePrice(rs.getBigDecimal("close_price"));
                    stockPriceHistoryVO.setHighPrice(rs.getBigDecimal("high_price"));
                    stockPriceHistoryVO.setLowPrice(rs.getBigDecimal("low_price"));
                    return stockPriceHistoryVO;
                });
        return priceHistoryList;
    }
}
