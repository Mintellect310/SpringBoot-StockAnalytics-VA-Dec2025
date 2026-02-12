package io.endeavour.stocks.validation;

import io.endeavour.stocks.request.TopPerformingStocksRequestVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.validation.Errors;
import org.springframework.validation.Validator;

import java.time.LocalDate;

@Component
public class TopPerformingStocksValidator implements Validator {
    private static final Logger LOGGER = LoggerFactory.getLogger(TopPerformingStocksValidator.class);

    @Override
    public boolean supports(Class<?> clazz) {
        return TopPerformingStocksRequestVO.class.isAssignableFrom(clazz);
    }

    @Override
    public void validate(Object target, Errors errors) {
        TopPerformingStocksRequestVO request = (TopPerformingStocksRequestVO) target;

        if(isFromDateMoreThanToDate(request.getFromDate(), request.getToDate())) {
            errors.reject("invalid.Dates", "fromDate cannot be greater than toDate in TopPerformingStocksRequestVO");
        }
    }

    private boolean isFromDateMoreThanToDate(LocalDate fromDate, LocalDate toDate) {
        return fromDate.isAfter(toDate);
    }
}
