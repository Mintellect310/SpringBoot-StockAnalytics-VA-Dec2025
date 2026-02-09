package io.endeavour.stocks.repository.stocks;

import io.endeavour.stocks.entity.stocks.StockFundamentals;
import io.endeavour.stocks.vo.FundamentalsPriceHistoryVO;
import io.endeavour.stocks.vo.Top3StockBySectorVO;
import io.endeavour.stocks.vo.TopStockBySectorVO;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface StockFundamentalsRepository extends JpaRepository<StockFundamentals, String> {

    // This will tell JPA to get left joins on Stock, Sector, and Subsector entities and their respective tables
    // One way to overcome the N+1 problem wih ORM frameworks
    @EntityGraph(attributePaths = {"stock", "sector", "subsector"})
    List<StockFundamentals> findAll();

    // Method that gets list of Stock Fundamentals by Sector ID
    // Make sure the field being searched on exists, and should be after an underscore
    @EntityGraph(attributePaths = {"stock", "sector", "subsector"})
    List<StockFundamentals> findBySector_SectorId(int sectorId);

    // Scalar Queries
    // this is an Abstract Method
    @Query(name = "StockFundamentals.TopStockBySector", nativeQuery = true)
    List<TopStockBySectorVO> getTopStockForEachSector();

    @Query(name = "StockFundamentals.Top3StockBySector", nativeQuery = true)
    List<Top3StockBySectorVO> getTop3StockForEachSector();

    @Query(name = "StockPriceHistory.FundamentalsPriceHistory", nativeQuery = true)
    List<FundamentalsPriceHistoryVO> getFundamentalsPriceHistory(@Param(value = "fromDate") LocalDate startDate,
                                                                 @Param(value = "toDate") LocalDate endDate,
                                                                 @Param(value = "tickerSymbol") String tickerSymbol);

    @Query(nativeQuery = true,
            value = """
                    select *
                    from endeavour.stock_fundamentals sf
                    where sf.market_cap is not null
                    order by sf.market_cap desc
                    limit :limitValue
                    """)
    List<StockFundamentals> getTopNStocksSQL(@Param(value = "limitValue") int num);

    // Get all non-null current ratio stock fundamentals using JPQL
    // // Approach 1
    // @Query(value = """
    //         select
    //             sf
    //         from
    //             StockFundamentals sf
    //         where
    //             sf.currentRatio is not null
    //         order by sf.currentRatio desc""")
    // // Solves your N+1 problem by doing a join
    // @EntityGraph(attributePaths = {"stock", "sector", "subsector"})

    // Approach 2
    @Query(value = """
            select
                sf
            from
                StockFundamentals sf
                join fetch sf.sector
                join fetch sf.subsector
                join fetch sf.stock
            where
                sf.currentRatio is not null
            order by sf.currentRatio desc""")
    List<StockFundamentals> getNonNullCurrentRatioStocks();
}
