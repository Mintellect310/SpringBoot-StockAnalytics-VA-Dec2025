package io.endeavour.stocks.repository.stocks;

import io.endeavour.stocks.entity.stocks.StockFundamentals;
import io.endeavour.stocks.vo.TopStockBySectorVO;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface StockFundamentalsRepository extends JpaRepository<StockFundamentals, String> {

    //This will tell JPA to do left joins on Stock, Sector and SubSector entities and their respective DB tables
    //One way to overcome  N+1 problem with ORM frameworks
    @EntityGraph(attributePaths = {"stock","sector","subSector" })
    List<StockFundamentals> findAll();

    //Method that gets Stock Fundamentals by sectorID
    //Make sure the field being searched on exists, and should be after '_'
    @EntityGraph(attributePaths = {"stock", "sector","subSector"})
    List<StockFundamentals> findBySector_SectorID(int sectorID);

    //JPA Scalar queries
    //abstract method
    @Query(name = "StockFundamentals.TopStockBySector", nativeQuery = true)
    List<TopStockBySectorVO> getTopStockForEachSector();

    @Query(name = "StockFundamentals.Top3StockBySector", nativeQuery = true)
    List<TopStockBySectorVO> getTop3StocksForEachSector();

    @Query(nativeQuery = true,
            value = """
                select
                    *
                from
                    endeavour.stock_fundamentals sf
                where
                    sf.market_cap is not null
                order by sf.market_cap desc
                limit :limitValue """
    )
    List<StockFundamentals> getTopNStocksSQL(@Param(value = "limitValue") int num);

//    @Query(value = """
//                select
//                    sf
//                from
//                    StockFundamentals sf
//                where
//                    sf.currentRatio is not null
//                order by sf.currentRatio desc"""
//    )
//    @EntityGraph(attributePaths = {"stock", "sector", "subSector"}) //Solves your N+1 problem by doing a join
    @Query(value = """
               select
                    sf
               from
                    StockFundamentals sf
                    join fetch sf.sector
                    join fetch sf.subSector 
                    join fetch sf.stock
               where
                    sf.currentRatio is not null
               order by sf.currentRatio desc"""
    )
    List<StockFundamentals> getNonNullCurrentRatioStocks();
}
