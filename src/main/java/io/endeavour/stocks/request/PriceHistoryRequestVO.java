package io.endeavour.stocks.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.util.List;

public class PriceHistoryRequestVO {

    @NotNull(message = "tickersList is mandatory and cannot be null")
    @NotEmpty(message = "tickersList cannot be blank")
    private List<String> tickersList;

    @NotNull(message = "From Date is mandatory and cannot be null")
    @Past(message = "From Date cannot be current Date or in the future")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate fromDate;

    @NotNull(message = "To Date is mandatory and cannot be null")
    @Past(message = "To Date cannot be current Date or in the future")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate toDate;

    public List<String> getTickersList() {
        return tickersList;
    }

    public void setTickersList(List<String> tickersList) {
        this.tickersList = tickersList;
    }

    public LocalDate getFromDate() {
        return fromDate;
    }

    public void setFromDate(LocalDate fromDate) {
        this.fromDate = fromDate;
    }

    public LocalDate getToDate() {
        return toDate;
    }

    public void setToDate(LocalDate toDate) {
        this.toDate = toDate;
    }
}
