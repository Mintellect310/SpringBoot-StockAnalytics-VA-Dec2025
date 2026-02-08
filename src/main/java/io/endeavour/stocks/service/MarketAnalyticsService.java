package io.endeavour.stocks.service;

import io.endeavour.stocks.dao.PriceHistoryDAO;
import io.endeavour.stocks.dao.StockFundamentalsDAO;
import io.endeavour.stocks.entity.stocks.Sector;
import io.endeavour.stocks.entity.stocks.StockFundamentals;
import io.endeavour.stocks.entity.stocks.StocksPriceHistory;
import io.endeavour.stocks.entity.stocks.StocksPriceHistoryPK;
import io.endeavour.stocks.repository.stocks.SectorRepository;
import io.endeavour.stocks.repository.stocks.StockFundamentalsRepository;
import io.endeavour.stocks.repository.stocks.StocksPriceHistoryRepository;
import io.endeavour.stocks.vo.StockFundamentalsWithNameVO;
import io.endeavour.stocks.vo.StockPriceHistoryVO;
import io.endeavour.stocks.vo.TopStockBySectorVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
public class MarketAnalyticsService {

    private static final Logger LOGGER = LoggerFactory.getLogger(MarketAnalyticsService.class);

    // @Autowired // by name
    private PriceHistoryDAO priceHistoryDAO;
    private StockFundamentalsDAO stockFundamentalsDAO;

    StockFundamentalsRepository stockFundamentalsRepository;
    SectorRepository sectorRepository;
    StocksPriceHistoryRepository stocksPriceHistoryRepository;

    @Autowired // Constructor Autowiring
    public MarketAnalyticsService(PriceHistoryDAO priceHistoryDAO, StockFundamentalsDAO stockFundamentalsDAO, StockFundamentalsRepository stockFundamentalsRepository, SectorRepository sectorRepository, StocksPriceHistoryRepository stocksPriceHistoryRepository) {
        this.priceHistoryDAO = priceHistoryDAO;
        this.stockFundamentalsDAO = stockFundamentalsDAO;
        this.stockFundamentalsRepository = stockFundamentalsRepository;
        this.sectorRepository = sectorRepository;
        this.stocksPriceHistoryRepository = stocksPriceHistoryRepository;
    }

    public List<StockPriceHistoryVO> getSinglePriceHistory(
            String tickerSymbol,
            LocalDate fromDate,
            LocalDate toDate,
            Optional<String> sortColumn,
            Optional<String> sortOrder
    ) {
        String sortColumnString = sortColumn.orElse("TRADINGDATE");
        String sortOrderString = sortOrder.orElse("ASC");

        Comparator<StockPriceHistoryVO> sortComparator = switch (sortColumnString.toUpperCase()) {
            case "TRADINGDATE" -> Comparator.comparing(StockPriceHistoryVO::getTradingDate);
            case "OPENPRICE" -> Comparator.comparing(StockPriceHistoryVO::getOpenPrice);
            case "CLOSEPRICE" -> Comparator.comparing(StockPriceHistoryVO::getClosePrice);
            case "HIGHPRICE" -> Comparator.comparing(StockPriceHistoryVO::getHighPrice);
            case "LOWPRICE" -> Comparator.comparing(StockPriceHistoryVO::getLowPrice);
            case "TICKERSYMBOL" -> Comparator.comparing(StockPriceHistoryVO::getTickerSymbol);
            default -> throw new IllegalStateException("Unexpected Value: " + sortColumnString.toUpperCase());
        };

        // If sortOrder is reversed, reverse the comparator
        if (sortOrderString.equalsIgnoreCase("DESC")) {
            sortComparator = sortComparator.reversed();
        }

        List<StockPriceHistoryVO> priceHistoryList = priceHistoryDAO.getSingleStockPriceHistory(tickerSymbol, fromDate, toDate);
        priceHistoryList.sort(sortComparator);

        return priceHistoryList;
    }

    public List<StockPriceHistoryVO> getMultiplePriceHistory(List<String> tickersList, LocalDate fromDate, LocalDate toDate) {
        return priceHistoryDAO.getMultiplePriceHistory(tickersList, fromDate, toDate);
    }

    public List<StockFundamentalsWithNameVO> getAllStockFundamentalsWithNames() {
        List<StockFundamentalsWithNameVO> allStockFundamentalsWithNamesList = stockFundamentalsDAO.getAllStockFundamentalsWithNames();

        if (allStockFundamentalsWithNamesList.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No Stock Fundamentals ");
        }

        allStockFundamentalsWithNamesList.sort(Comparator.comparing(StockFundamentalsWithNameVO::getTickerName));
        return allStockFundamentalsWithNamesList;
    }

    public List<StockFundamentals> getAllStockFundamentalsJPA() {
        List<StockFundamentals> stockFundamentalsList = stockFundamentalsRepository.findAll();
        return stockFundamentalsList;
    }


    public List<Sector> getAllStocks() {
        return sectorRepository.findAll();
    }

    public List<StockFundamentals> getStockFundamentalsForSector(int sectorId) {
        return stockFundamentalsRepository.findBySector_SectorId(sectorId);
    }

    public Optional<StocksPriceHistory> getSpecificStocksPriceHistory(String tickerSymbol, LocalDate tradingDate) {
        StocksPriceHistoryPK priceHistoryPK = new StocksPriceHistoryPK();
        priceHistoryPK.setTickerSymbol(tickerSymbol);
        priceHistoryPK.setTradingDate(tradingDate);

        return stocksPriceHistoryRepository.findById(priceHistoryPK);
    }

    public List<TopStockBySectorVO> getTopStockForEachSector() {
        return stockFundamentalsRepository.getTopStockForEachSector();
    }
}
