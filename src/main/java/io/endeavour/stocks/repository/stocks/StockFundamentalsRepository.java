package io.endeavour.stocks.repository.stocks;

import io.endeavour.stocks.entity.stocks.StockFundamentals;
import io.endeavour.stocks.vo.Top3StockBySectorVO;
import io.endeavour.stocks.vo.TopStockBySectorVO;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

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
}
