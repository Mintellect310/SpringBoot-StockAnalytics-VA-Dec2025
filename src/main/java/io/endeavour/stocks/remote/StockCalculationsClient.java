package io.endeavour.stocks.remote;

import io.endeavour.stocks.config.StockCalcAPIConfig;
import io.endeavour.stocks.remote.vo.CumulativeReturnRequestVO;
import io.endeavour.stocks.remote.vo.CumulativeReturnResponseVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.time.LocalDate;
import java.util.List;

/**
 * This interface represents the Calculations API
 * Each abstract method in this interface represents an end point of the API
 */
@FeignClient(name = "stockCalculationsClient", url = "${client.stock-calculations.url}", configuration = {StockCalcAPIConfig.class})
public interface StockCalculationsClient {

    // Each end point of the calculations API becomes an abstract method in this interface

    /**
     * This abstract method represents a Cumulative Return endPoint that takes as an input
     * the timeframe and the list of stock ticker symbols for which the cumulative return
     * performance need to be calculated
     * @param startDate
     * @param endDate
     * @param requestVO
     * @return
     */
    @PostMapping(value = "/calculate/cumulative-return/{fromDate}/{toDate}")
    public List<CumulativeReturnResponseVO> getCumulativeReturn(@PathVariable(name = "fromDate") @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
                                                                @PathVariable(name = "toDate") @DateTimeFormat(pattern =
                                                                        "yyyy-MM-dd") LocalDate endDate,
                                                                @RequestBody CumulativeReturnRequestVO requestVO);
}
