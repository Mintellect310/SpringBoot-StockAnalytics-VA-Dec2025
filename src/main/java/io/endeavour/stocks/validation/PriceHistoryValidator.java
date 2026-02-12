package io.endeavour.stocks.validation;

import io.endeavour.stocks.repository.stocks.StockFundamentalsRepository;
import io.endeavour.stocks.request.FundamentalPriceHistoryRequestVO;
import io.endeavour.stocks.request.PriceHistoryRequestVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.validation.Errors;
import org.springframework.validation.Validator;

import java.time.LocalDate;

/***
 * Custom validator that handles business validation in Layer 2
 */
@Component
public class PriceHistoryValidator implements Validator {

    private static final Logger LOGGER = LoggerFactory.getLogger(PriceHistoryValidator.class);

    @Autowired
    StockFundamentalsRepository stockFundamentalsRepository;

    /**
     * This support method decides what VO(End points) get validated by this validator
     * @param clazz would be the Request VO of type PriceHistoryRequestVO or FundamentalPriceHistoryRequestVO that we want to validate
     * @return
     */
    @Override
    public boolean supports(Class<?> clazz) {
        if(PriceHistoryRequestVO.class.isAssignableFrom(clazz) || FundamentalPriceHistoryRequestVO.class.isAssignableFrom(clazz)){
            return true;
        }
        return false;
    }

    /**
     * This method will have logic to actually validate the input Requesst VO
     * and add to errors
     * @param target the Request VO object that is to be validated
     * @param errors contextual state about the validation process
     * When something gets added to the errors object by a validator, Spring knows
     * that validation failed and will bypass the Controller-Service-DAO pipeline
     */
    @Override
    public void validate(Object target, Errors errors) {
        LOGGER.info("In the validate method of {}", getClass());
        if(target instanceof PriceHistoryRequestVO){ //Statements checks if target is of type PriceHistoryRequestVO
            PriceHistoryRequestVO request = (PriceHistoryRequestVO)target; //Object typecasting of target to PriceHistoryRequestVO
            validatePriceHistoryVO(request, errors);
        }else if(target instanceof FundamentalPriceHistoryRequestVO){
            FundamentalPriceHistoryRequestVO request = (FundamentalPriceHistoryRequestVO)target;
            validateFundamentalPriceHistoryRequestVO(request, errors);
        }
    }

    /**
     * Method that validates FundamentalPriceHistoryRequestVO and adds to the Errors object
     * @param request
     * @param errors
     */
    private void validateFundamentalPriceHistoryRequestVO(FundamentalPriceHistoryRequestVO request, Errors errors) {

        //Check 1 : First validation - From Date cannot be greater than ToDate
        if(isFromDateMoreThanToDate(request.getStartDate(), request.getEndDate())){
            //Adding Global error using reject
            errors.reject("invalid.Dates", "Start Date cannot be greater than End Date");
        }

        //Check 2 : Check if entered tickerSymbol is valid
        if(isTickerSymbolNotValid(request.getTickerSymbol())){
            //Adding a field error using rejectValue
            errors.rejectValue("tickerSymbol", "ticker.NotValid", "Entered ticker Symbol is not present in the Stocks DB");
        }
    }


    /**
     * Method that validates PriceHistoryRequestVO and adds to the Errors object
     * @param request
     * @param errors
     */
    private void validatePriceHistoryVO(PriceHistoryRequestVO request, Errors errors) {
        //Check 1 : First validation - From Date cannot be greater than ToDate
        if(isFromDateMoreThanToDate(request.getFromDate(), request.getToDate())){
            //Adding Global error using reject
            errors.reject("invalid.Dates", "FromDate cannot be greater than ToDate");
        }

        //Check 2: See if every TickerSymbol in the list is valid or not
        for (int i = 0; i < request.getTickersList().size(); i++) {
            String currentTicker = request.getTickersList().get(i);
            if(isTickerSymbolNotValid(currentTicker)){
                errors.rejectValue(
                        "tickersList",
                        "ticker.NotValid",
                        new Object[]{currentTicker},
                        "Entered ticker Symbol is not present in the Stocks DB"
                );
            }
        }
    }

    /**
     * Hits the database, specifically the Stock Fundamentals table to check if the ticker exists or not
     * @param tickerSymbol
     */
    private boolean isTickerSymbolNotValid(String tickerSymbol) {
        return !stockFundamentalsRepository.existsById(tickerSymbol);
    }

    /**
     * Method that checks if fromDate is greater than toDate
     * @param fromDate
     * @param toDate
     * @return
     */
    private boolean isFromDateMoreThanToDate(LocalDate fromDate, LocalDate toDate) {
        return fromDate.isAfter(toDate);
    }
}
