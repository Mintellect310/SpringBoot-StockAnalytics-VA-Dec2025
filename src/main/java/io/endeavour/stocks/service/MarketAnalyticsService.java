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
import io.endeavour.stocks.vo.StockFundamentalsWithNamesVO;
import io.endeavour.stocks.vo.StockPriceHistoryVO;
import io.endeavour.stocks.vo.TopStockBySectorVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
public class MarketAnalyticsService {

    private static final Logger LOGGER = LoggerFactory.getLogger(MarketAnalyticsService.class);

//    @Autowired //Autowire by name
    PriceHistoryDAO priceHistoryDAO;
    StockFundamentalsDAO stockFundamentalsDAO;
    StockFundamentalsRepository stockFundamentalsRepository;
    SectorRepository sectorRepository;
    StocksPriceHistoryRepository stocksPriceHistoryRepository;

    @Autowired //Constructor autowiring
    public MarketAnalyticsService(PriceHistoryDAO priceHistoryDAO,
                                  StockFundamentalsDAO stockFundamentalsDAO,
                                  StockFundamentalsRepository stockFundamentalsRepository,
                                  SectorRepository sectorRepository,
                                  StocksPriceHistoryRepository stocksPriceHistoryRepository) {
        this.priceHistoryDAO = priceHistoryDAO;
        this.stockFundamentalsDAO = stockFundamentalsDAO;
        this.stockFundamentalsRepository=stockFundamentalsRepository;
        this.sectorRepository=sectorRepository;
        this.stocksPriceHistoryRepository=stocksPriceHistoryRepository;
    }

    public List<StockPriceHistoryVO> getSinglePriceHistory(String tickerSymbol, LocalDate fromDate, LocalDate toDate, Optional<String> sortColumn, Optional<String> sortOrder){

        String sortColumnString = sortColumn.orElse("TRADINGDATE");
        String sortOrderString = sortOrder.orElse("ASC");

        Comparator sortComparator = switch(sortColumnString.toUpperCase()) {
            case ("TRADINGDATE") -> Comparator.comparing(StockPriceHistoryVO::getTradingDate);
            case ("OPENPRICE") -> Comparator.comparing(StockPriceHistoryVO::getOpenPrice);
            case ("CLOSEPRICE") -> Comparator.comparing(StockPriceHistoryVO::getClosePrice);
            case ("HIGHPRICE") -> Comparator.comparing(StockPriceHistoryVO::getHighPrice);
            case ("LOWPRICE") -> Comparator.comparing(StockPriceHistoryVO::getLowPrice);
            case ("TICKERSYMBOL") -> Comparator.comparing(StockPriceHistoryVO::getTickerSymbol);
            default -> throw new IllegalStateException("Unexpected Column value entered " + sortColumnString.toUpperCase());
        };

        //If sortOrder is desc, reverse the comparator
        if(sortOrderString.equalsIgnoreCase("DESC")){
            sortComparator = sortComparator.reversed();
        }

        List<StockPriceHistoryVO> priceHistoryList = priceHistoryDAO.getSingleStockPriceHistory(tickerSymbol, fromDate, toDate);

        priceHistoryList.sort(sortComparator);

        return priceHistoryList;
    }


    public List<StockPriceHistoryVO> getMultiplePriceHistory(List<String> tickersList, LocalDate fromDate, LocalDate toDate) {
        return priceHistoryDAO.getMultiplePriceHistory(tickersList, fromDate, toDate);
    }

    public List<StockFundamentalsWithNamesVO> getAllStockFundamentalsWithNames(){
        return stockFundamentalsDAO.getAllStockFundamentalsWithNames()
                .stream()
                .sorted(Comparator.comparing(StockFundamentalsWithNamesVO::getTickerName))
                .toList();
    }

    public List<StockFundamentals> getAllStockFundamentalsJPA() {
        List<StockFundamentals> stocksList = stockFundamentalsRepository.findAll();
        Collections.sort(stocksList);
        return stocksList;
    }

    public List<Sector> getAllSectorsJPA() {
        return sectorRepository.findAll();
    }

    public List<StockFundamentals> getStockFundamentalsForSector(int sectorID) {
        return stockFundamentalsRepository.findBySector_SectorID(sectorID);
    }

    public Optional<StocksPriceHistory> getSpecificStockPriceHistory(String tickerSymbol, LocalDate tradingDate) {

        StocksPriceHistoryPK priceHistoryPK = new StocksPriceHistoryPK();
        priceHistoryPK.setTickerSymbol(tickerSymbol);
        priceHistoryPK.setTradingDate(tradingDate);

        return stocksPriceHistoryRepository.findById(priceHistoryPK);
    }

    public List<TopStockBySectorVO> getTopStockForEachSector() {
        List<TopStockBySectorVO> topStockForEachSectorList = stockFundamentalsRepository.getTopStockForEachSector();
        topStockForEachSectorList.sort(Comparator.comparing(TopStockBySectorVO::getSectorName));
        return topStockForEachSectorList;
    }
}
