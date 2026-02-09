package io.endeavour.stocks.dao;

import io.endeavour.stocks.StockException;
import io.endeavour.stocks.entity.stocks.StockFundamentals;
import io.endeavour.stocks.vo.StockFundamentalsWithNamesVO;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class StockFundamentalsDAO {

    private static final Logger LOGGER = LoggerFactory.getLogger(StockFundamentalsDAO.class);

    @Autowired
    @Qualifier(value = "entityManagerFactory") //Creating entityManager from the EntityManagerFactory of StocksDB
    EntityManager entityManager;

    NamedParameterJdbcTemplate namedParameterJdbcTemplate;

    @Autowired
    public StockFundamentalsDAO(NamedParameterJdbcTemplate namedParameterJdbcTemplate) {
        this.namedParameterJdbcTemplate = namedParameterJdbcTemplate;
    }

    /**
     * Using JPQL through EntityManager as JPQL does not support limit functionality natively
     * This can only be acheived in Java code
     * @param num
     * @return
     */
    public List<StockFundamentals> getTopNStocksJPQL(int num){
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
        query.setMaxResults(num); //limit functionality enforced via Java
        List<StockFundamentals> resultList = query.getResultList();
        return resultList;
    }

    /**
     * Method that uses Criteria API
     * @param num
     * @return
     */
    public List<StockFundamentals> getTopNStocksCriteriaAPI(int num){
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

    public List<StockFundamentalsWithNamesVO> getAllStockFundamentalsWithNames(){

        List<StockFundamentalsWithNamesVO> stockFndNamesList = new ArrayList<>();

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
        LOGGER.info("Query being executed for StockFundamentals is {} ", query);

        try{
            stockFndNamesList = namedParameterJdbcTemplate.query(query, (rs, rowNum) -> { //Lambda function for RowMapper
                StockFundamentalsWithNamesVO stockFundamentalsWithNamesVO = new StockFundamentalsWithNamesVO(
                        rs.getString("ticker_symbol")
                );
                stockFundamentalsWithNamesVO.setTickerName(rs.getString("ticker_name"));
                stockFundamentalsWithNamesVO.setSectorName(rs.getString("sector_name"));
                stockFundamentalsWithNamesVO.setSubSectorName(rs.getString("subsector_name"));
                stockFundamentalsWithNamesVO.setMarketCap(rs.getBigDecimal("market_cap"));
                stockFundamentalsWithNamesVO.setCurrentRatio(rs.getDouble("current_ratio"));
                return stockFundamentalsWithNamesVO;
            });
            LOGGER.info("Returning a List of size {}  retrieved from the database", stockFndNamesList.size());
        } catch (Exception e) {
            LOGGER.error("Retrieving Stock Fundamentals data failed with the reason {}", e.getCause());
            throw new StockException("Retreiveing Stock Fundamentals data failed", e);
        }

        return stockFndNamesList;
    }
}
