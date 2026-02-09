package io.endeavour.stocks.dao;

import io.endeavour.stocks.StockException;
import io.endeavour.stocks.entity.stocks.StockFundamentals;
import io.endeavour.stocks.vo.StockFundamentalsWithNameVO;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class StockFundamentalsDAO {
    private static final Logger LOGGER = LoggerFactory.getLogger(StockFundamentalsDAO.class);

    @Autowired
    // Creating entityManager from the EntityManagerFactory of StocksDB
    @Qualifier(value = "entityManagerFactory")
    EntityManager entityManager;

    private NamedParameterJdbcTemplate namedParameterJdbcTemplate;

    @Autowired
    public StockFundamentalsDAO(NamedParameterJdbcTemplate namedParameterJdbcTemplate) {
        this.namedParameterJdbcTemplate = namedParameterJdbcTemplate;
    }

    /**
     * Using JPQL through entityManager as JPQL does not support limit functionality natively
     * @param num
     * @return
     */
    public List<StockFundamentals> getTopNStocksJPQL(int num) {
        String jpqlQuery = """
                select
                    sf
                from
                    StockFundamentals sf
                where
                    sf.marketCap is not null
                order by sf.marketCap desc
                """;
        TypedQuery<StockFundamentals> query = entityManager.createQuery(jpqlQuery, StockFundamentals.class);
        query.setMaxResults(num);
        List<StockFundamentals> resultList = query.getResultList();
        return resultList;
    }

    /**
     * Method that uses Criteria API
     * @param num top "num" number of stocks by market cap from stock fundamentals table
     * @return
     */
    public List<StockFundamentals> getTopNStocksCriteriaAPI(int num) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<StockFundamentals> criteriaQuery = cb.createQuery(StockFundamentals.class);
        Root<StockFundamentals> root = criteriaQuery.from(StockFundamentals.class);
        criteriaQuery.select(root)
                .where(cb.isNotNull(root.get("marketCap")))
                .orderBy(cb.desc(root.get("marketCap")));
        List<StockFundamentals> resultList = entityManager.createQuery(criteriaQuery)
                .setMaxResults(num)
                .getResultList();
        return resultList;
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
