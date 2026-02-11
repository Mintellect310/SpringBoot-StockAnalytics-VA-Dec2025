package io.endeavour.stocks.validation;

import io.endeavour.stocks.repository.stocks.StockFundamentalsRepository;
import io.endeavour.stocks.repository.stocks.StocksPriceHistoryRepository;
import io.endeavour.stocks.request.SpecificPriceHistoryRequestVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.validation.Errors;
import org.springframework.validation.Validator;

@Component
public class SpecificPriceHistoryValidator implements Validator {

    private static final Logger LOGGER = LoggerFactory.getLogger(SpecificPriceHistoryValidator.class);

    @Autowired
    StockFundamentalsRepository stockFundamentalsRepository;

    @Autowired
    StocksPriceHistoryRepository stocksPriceHistoryRepository;

    @Override
    public boolean supports(Class<?> clazz) {
        if(SpecificPriceHistoryRequestVO.class.isAssignableFrom(clazz)){
            return true;
        }
        return false;
    }

    @Override
    public void validate(Object target, Errors errors) {
        SpecificPriceHistoryRequestVO request = (SpecificPriceHistoryRequestVO)target;

        //Check 1 : Check if entered tickerSymbol is valid
        if(isTickerSymbolNotValid(request.getTickerSymbol())){
            errors.rejectValue("tickerSymbol","ticker.NotValid", "Entered ticker Symbol is not present in the Stocks DB");
        }

        //Check 2: Check if the trading Date is a weekend or not
        if(request.getTradingDate().getDayOfWeek().getValue()==6 || request.getTradingDate().getDayOfWeek().getValue()==7){
            errors.rejectValue("tradingDate", "tradingDate.weekend", "Entered date is a weekend when the Stock Market does not operate");
        }

        //Check 3: Check if trading Date is more than the date range for which data is available in the Stocks DB
        if(request.getTradingDate().isAfter(stocksPriceHistoryRepository.getMaxTradingDate_tradingDate())){
            errors.rejectValue("tradingDate", "tradingDate.NotAvailable", "Stocks DB does not contain data for the tradingDate entered");
        }
    }

    /**
     * Hits the database, specifically the Stock Fundamentals table to check if the ticker exists or not
     * @param tickerSymbol
     */
    private boolean isTickerSymbolNotValid(String tickerSymbol) {
        return !stockFundamentalsRepository.existsById(tickerSymbol);
    }
}
