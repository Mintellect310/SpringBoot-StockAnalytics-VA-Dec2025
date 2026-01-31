package io.endeavour.stocks.dao;

import io.endeavour.stocks.StockException;
import io.endeavour.stocks.vo.StockFundamentalsWithNameVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class StockFundamentalsDAO {
    private static final Logger LOGGER = LoggerFactory.getLogger(StockFundamentalsDAO.class);

    private NamedParameterJdbcTemplate namedParameterJdbcTemplate;

    @Autowired
    public StockFundamentalsDAO(NamedParameterJdbcTemplate namedParameterJdbcTemplate) {
        this.namedParameterJdbcTemplate = namedParameterJdbcTemplate;
    }

    public List<StockFundamentalsWithNameVO> getAllStockFundamentalsWithNames() {
        String query = """
                select
                    sf.ticker_symbol,
                    sl.ticker_name,
                    sf.market_cap,
                    sf.current_ratio,
                    sl2.sector_name,
                    sl3.subsector_name
                from
                    endeavour.stock_fundamentals sf
                    join endeavour.stocks_lookup sl on sf.ticker_symbol = sl.ticker_symbol
                    join endeavour.sector_lookup sl2 on sf.sector_id = sl2.sector_id
                    join endeavour.subsector_lookup sl3 on sf.subsector_id = sl3.subsector_id
                """;

        LOGGER.info("Query being executed for StockFundamentals is {}", query);

        List<StockFundamentalsWithNameVO> stockFndNamesList;
        try {
            stockFndNamesList = namedParameterJdbcTemplate.query(query, (rs, rowNum) -> {
                StockFundamentalsWithNameVO stockFundamentalsWithNameVO = new StockFundamentalsWithNameVO(rs.getString("ticker_symbol"));
                stockFundamentalsWithNameVO.setTickerName(rs.getString("ticker_name"));
                stockFundamentalsWithNameVO.setMarketCap(rs.getBigDecimal("market_cap"));
                stockFundamentalsWithNameVO.setCurrentRatio(rs.getBigDecimal("current_ratio"));
                stockFundamentalsWithNameVO.setSectorName(rs.getString("sector_name"));
                stockFundamentalsWithNameVO.setSubsectorName(rs.getString("subsector_name"));
                return stockFundamentalsWithNameVO;
            });

            LOGGER.info("Returning a list of size {} retrieved from the database", stockFndNamesList.size());
        } catch (DataAccessException e) {
            LOGGER.error("Retrieving stock fundamentals data failed with the reason {}", e.getMessage());
            throw new StockException("Retrieving Stock Fundamentals data failed", e);
        }

        return stockFndNamesList;
    }
}
