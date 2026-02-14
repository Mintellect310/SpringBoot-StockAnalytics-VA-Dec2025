package io.endeavour.stocks.service;

import io.endeavour.stocks.StockException;
import io.endeavour.stocks.dao.PriceHistoryDAO;
import io.endeavour.stocks.dao.StockFundamentalsDAO;
import io.endeavour.stocks.entity.stocks.*;
import io.endeavour.stocks.remote.StockCalculationsClient;
import io.endeavour.stocks.remote.vo.CumulativeReturnRequestVO;
import io.endeavour.stocks.remote.vo.CumulativeReturnResponseVO;
import io.endeavour.stocks.repository.stocks.SectorRepository;
import io.endeavour.stocks.repository.stocks.StockFundamentalsRepository;
import io.endeavour.stocks.repository.stocks.StocksPriceHistoryRepository;
import io.endeavour.stocks.vo.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class MarketAnalyticsService {

    private static final Logger LOGGER = LoggerFactory.getLogger(MarketAnalyticsService.class);

    // @Autowired // by name
    private PriceHistoryDAO priceHistoryDAO;
    private StockFundamentalsDAO stockFundamentalsDAO;

    StockFundamentalsRepository stockFundamentalsRepository;
    SectorRepository sectorRepository;
    StocksPriceHistoryRepository stocksPriceHistoryRepository;
    StockCalculationsClient stockCalculationsClient;

    @Autowired // Constructor Autowiring
    public MarketAnalyticsService(PriceHistoryDAO priceHistoryDAO, StockFundamentalsDAO stockFundamentalsDAO,
                                  StockFundamentalsRepository stockFundamentalsRepository,
                                  SectorRepository sectorRepository,
                                  StocksPriceHistoryRepository stocksPriceHistoryRepository,
                                  StockCalculationsClient stockCalculationsClient) {
        this.priceHistoryDAO = priceHistoryDAO;
        this.stockFundamentalsDAO = stockFundamentalsDAO;
        this.stockFundamentalsRepository = stockFundamentalsRepository;
        this.sectorRepository = sectorRepository;
        this.stocksPriceHistoryRepository = stocksPriceHistoryRepository;
        this.stockCalculationsClient = stockCalculationsClient;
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

    public List<SectorWithTop3StocksVO> getTop3StockForEachSector() {
        List<Top3StockBySectorVO> top3StockForEachSectorList = stockFundamentalsRepository.getTop3StockForEachSector();

        Map<Integer, SectorWithTop3StocksVO> sectorIdVOMap = new HashMap<>();
        top3StockForEachSectorList.forEach(top3StockBySectorVO -> {
            SectorWithTop3StocksVO sectorWithTop3StocksVO = sectorIdVOMap.computeIfAbsent(top3StockBySectorVO.getSectorId(), sectorId -> new SectorWithTop3StocksVO(sectorId, top3StockBySectorVO.getSectorName()));
            sectorWithTop3StocksVO.getTopStocks().add(new SFMarketCapOnlyVO(top3StockBySectorVO.getTickerSymbol(), top3StockBySectorVO.getTickerName(), top3StockBySectorVO.getMarketCap()));
        });

        ArrayList<SectorWithTop3StocksVO> finalOutput = new ArrayList<>(sectorIdVOMap.values());
        finalOutput.sort(Comparator.comparing(SectorWithTop3StocksVO::getSectorId));
        finalOutput.forEach(sectorWithTop3StocksVO -> {
            sectorWithTop3StocksVO.getTopStocks()
                    .sort(Comparator.comparing(SFMarketCapOnlyVO::getMarketCap).reversed());
        });
        return finalOutput;
    }

    public FundamentalsPriceHistoryResponseVO getFundamentalsPriceHistory(LocalDate startDate, LocalDate endDate, String tickerSymbol) {
        List<FundamentalsPriceHistoryVO> fundamentalsPriceHistory = stockFundamentalsRepository.getFundamentalsPriceHistory(startDate, endDate, tickerSymbol);

        FundamentalsPriceHistoryVO fundamentalsPriceHistoryVO = fundamentalsPriceHistory.get(0);
        String tickerName = fundamentalsPriceHistoryVO.getTickerName();
        BigDecimal marketCap = fundamentalsPriceHistoryVO.getMarketCap();
        double currentRatio = fundamentalsPriceHistoryVO.getCurrentRatio();

        FundamentalsPriceHistoryResponseVO responseVO = new FundamentalsPriceHistoryResponseVO(tickerSymbol,
                tickerName, marketCap, currentRatio);

        fundamentalsPriceHistory.forEach(fphVO -> {
            TradingHistoryVO e = new TradingHistoryVO(fphVO.getTradingDate());
            e.setHighPrice(fphVO.getHighPrice());
            e.setLowPrice(fphVO.getLowPrice());
            e.setClosePrice(fphVO.getClosePrice());
            e.setOpenPrice(fphVO.getOpenPrice());

            responseVO.getTradingHistory().add(e);
        });

        return responseVO;
    }

    public List<StockFundamentals> getTopNStocksNativeSQL(int limitValue) {
        return stockFundamentalsRepository.getTopNStocksSQL(limitValue);
    }

    public List<StockFundamentals> getTopNStocksJPQL(int limitValue) {
        return stockFundamentalsDAO.getTopNStocksJPQL(limitValue);
    }

    public List<StockFundamentals> getTopNStocksCriteriaAPI(int limitValue) {
        return stockFundamentalsDAO.getTopNStocksCriteriaAPI(limitValue);
    }

    public List<StockFundamentals> getNonNullCurrentRatioStocks() {
        return stockFundamentalsRepository.getNonNullCurrentRatioStocks();
    }

    public List<StockFundamentals> getTopNPerformingStocks(LocalDate fromDate, LocalDate toDate, int num) {
        List<StockFundamentals> allStocksList = getAllStocksWithCumulativeReturn(fromDate, toDate);

        List<StockFundamentals> finalOutputList = allStocksList.stream()
                .filter(stockFundamentals -> stockFundamentals.getCumulativeReturn() != null)
                .sorted(Comparator.comparing(StockFundamentals::getCumulativeReturn).reversed())
                .limit(num)
                .toList();

        return finalOutputList;
    }

    public List<SubsectorTop5StocksVO> getTopPerformingStocksEachSubSector(LocalDate fromDate, LocalDate toDate) {
        List<StockFundamentals> allStocksWithCumulativeReturnList = getAllStocksWithCumulativeReturn(fromDate, toDate);

        Map<String, List<StockFundamentals>> stocksListBySubSectorNameMap = allStocksWithCumulativeReturnList.stream()
                .collect(Collectors.groupingBy(StockFundamentals::getSubSectorName));

        List<SubsectorTop5StocksVO> subsectorTop5StocksVOList = new ArrayList<>();

        final int NUM = 5;
        stocksListBySubSectorNameMap.forEach((subsectorName, stocksList) -> {
            List<StockFundamentals> topStocksList = stocksList.stream()
                    .filter(stockFundamentals -> stockFundamentals.getCumulativeReturn() != null)
                    .sorted(Comparator.comparing(StockFundamentals::getCumulativeReturn).reversed())
                    .limit(NUM)
                    .toList();

            SubsectorTop5StocksVO subsectorTop5StocksVO = new SubsectorTop5StocksVO(subsectorName, 0, null);
            topStocksList.forEach(topStock -> {
                subsectorTop5StocksVO.setSubSectorId(topStock.getSubsector().getSubsectorId());
                subsectorTop5StocksVO.setSectorName(topStock.getSectorName());

                StockWithCumulativeReturnVO stockWithCumulativeReturnVO = new StockWithCumulativeReturnVO(topStock.getTickerSymbol(), topStock.getTickerName(), topStock.getCumulativeReturn());
                subsectorTop5StocksVO.getTopStocks().add(stockWithCumulativeReturnVO);
            });

            List<StockWithCumulativeReturnVO> top5StocksList = subsectorTop5StocksVO.getTopStocks()
                    .stream()
                    .filter(topStock -> topStock.getCumulativeReturn() != null)
                    .sorted(Comparator.comparing(StockWithCumulativeReturnVO::getCumulativeReturn).reversed())
                    .limit(5)
                    .toList();

            subsectorTop5StocksVO.setTopStocks(top5StocksList);
            subsectorTop5StocksVOList.add(subsectorTop5StocksVO);
        });

        subsectorTop5StocksVOList.sort(Comparator.comparing(SubsectorTop5StocksVO::getSubSectorName));
        return subsectorTop5StocksVOList;
    }

    private List<StockFundamentals> getAllStocksWithCumulativeReturn(LocalDate fromDate, LocalDate toDate) {
        List<StockFundamentals> allStocksList = stockFundamentalsRepository.findAll();
        List<String> allTickerSymbolsList = allStocksList.stream()
                .map(StockFundamentals::getTickerSymbol)
                .toList();

        LOGGER.info("Sent {} of stocks is the Cumulative Return endpoint of the Calculations API",
                allTickerSymbolsList.size());

        CumulativeReturnRequestVO requestVO = new CumulativeReturnRequestVO();
        requestVO.setTickers(allTickerSymbolsList);

        List<CumulativeReturnResponseVO> cumulativeReturnList = stockCalculationsClient.getCumulativeReturn(fromDate, toDate, requestVO);

        if(cumulativeReturnList == null || cumulativeReturnList.isEmpty()) {
            throw new StockException("Calculation API is down");
        }

        // Convert above one-one list to a Map
        Map<String, BigDecimal> cumulativeReturnByTickerMap = cumulativeReturnList.stream()
                // code fix to handle the scenario when a null cumulative return is returned from the API call
                .filter(cumulativeReturnResponseVO -> cumulativeReturnResponseVO.getCumulativeReturn() != null)
                .collect(Collectors.toMap(
                        CumulativeReturnResponseVO::getTickerSymbol,
                        cumulativeReturnResponseVO -> cumulativeReturnResponseVO.getCumulativeReturn()
                ));

        LOGGER.info("Received cumulative return response for {} stocks from the calculations API",
                cumulativeReturnList.size());

        allStocksList.forEach(eachStock -> {
            eachStock.setCumulativeReturn(cumulativeReturnByTickerMap.get(eachStock.getTickerSymbol()));
        });
        return allStocksList;
    }


    public List<SubsectorTop5StocksVO> getTop5PerformingStocksBySubsector() {
        List<StockFundamentals> stockFundamentalsList = stockFundamentalsRepository.findAll();

        Map<Integer, List<StockFundamentals>> subsectorStockFundamentalsMap = stockFundamentalsList.stream()
                .collect(Collectors.groupingBy(
                        sf -> sf.getSubsector().getSubsectorId()
                ));

        Map<String, StockFundamentals> tickerSymbolSFMap = stockFundamentalsList.stream()
                .collect(Collectors.toMap(StockFundamentals::getTickerSymbol, sf -> sf));

        LocalDate startDate = stocksPriceHistoryRepository.getMinTradingDate_tradingDate();
        LocalDate endDate = stocksPriceHistoryRepository.getMaxTradingDate_tradingDate();

        Map<Integer, SubsectorTop5StocksVO> subsectorTop5StocksVOMap = new HashMap<>();
        subsectorStockFundamentalsMap.forEach((subSectorId, sfList) -> {
            List<String> tickersList = sfList.stream().map(StockFundamentals::getTickerSymbol).toList();

            CumulativeReturnRequestVO requestVO = new CumulativeReturnRequestVO();
            requestVO.setTickers(tickersList);

            List<CumulativeReturnResponseVO> cumulativeReturnList = stockCalculationsClient.getCumulativeReturn(startDate, endDate, requestVO);
            List<CumulativeReturnResponseVO> top5CRList = cumulativeReturnList.stream()
                    .sorted(Comparator.comparing(CumulativeReturnResponseVO::getCumulativeReturn).reversed())
                    .limit(5)
                    .toList();


            String subSectorName = sfList.get(0).getSubSectorName();
            int subsectorId = sfList.get(0).getSubsector().getSubsectorId();
            String sectorName = sfList.get(0).getSectorName();

            SubsectorTop5StocksVO vo = new SubsectorTop5StocksVO(subSectorName, subsectorId, sectorName);
            top5CRList.forEach(cumulativeReturnResponseVO -> {
                String tickerSymbol = cumulativeReturnResponseVO.getTickerSymbol();
                String tickerName = tickerSymbolSFMap.get(tickerSymbol).getTickerName();
                BigDecimal cumulativeReturn = cumulativeReturnResponseVO.getCumulativeReturn();

                vo.getTopStocks().add(new StockWithCumulativeReturnVO(tickerSymbol, tickerName, cumulativeReturn));
            });
            subsectorTop5StocksVOMap.put(subSectorId, vo);
        });

        // // Get cumulative returns of all tickers in stock fundamentals
        // List<String> tickersList = stockFundamentalsList.stream()
        //         .map(StockFundamentals::getTickerSymbol)
        //         .toList();
        //
        // CumulativeReturnRequestVO requestVO = new CumulativeReturnRequestVO();
        // requestVO.setTickers(tickersList);
        //
        // List<CumulativeReturnResponseVO> cumulativeReturnList = stockCalculationsClient.getCumulativeReturn(startDate, endDate, requestVO);
        //
        // // Convert this cumulative returns list into a Map
        // Map<String, BigDecimal> cumulativeReturnMap = cumulativeReturnList.stream()
        //         .collect(Collectors.toMap(CumulativeReturnResponseVO::getTickerSymbol,
        //                 CumulativeReturnResponseVO::getCumulativeReturn));
        //
        //
        // stockFundamentalsList.forEach(stockFundamentals -> {
        //     String subSectorName = stockFundamentals.getSubSectorName();
        //     int subSectorId = stockFundamentals.getSubsector().getSubsectorId();
        //     String sectorName = stockFundamentals.getSectorName();
        //
        //     SubsectorTop5StocksVO vo = subsectorTop5StocksVOMap.computeIfAbsent(subSectorId,
        //             (_subSectorId) -> new SubsectorTop5StocksVO(subSectorName, subSectorId, sectorName));
        //
        //     String tickerSymbol = stockFundamentals.getTickerSymbol();
        //     String tickerName = stockFundamentals.getTickerName();
        //     vo.getTopStocks().add(new StockWithCumulativeReturnVO(tickerSymbol,
        //             tickerName, cumulativeReturnMap.get(tickerSymbol)));
        // });

        return new ArrayList<>(subsectorTop5StocksVOMap.values());
    }
}
