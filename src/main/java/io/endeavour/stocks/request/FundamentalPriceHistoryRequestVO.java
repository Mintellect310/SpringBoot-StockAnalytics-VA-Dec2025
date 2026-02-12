package io.endeavour.stocks.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.util.Objects;

public class FundamentalPriceHistoryRequestVO {

    @NotNull(message = "Ticker Symbol is mandatory and cannot be null")
    @NotBlank(message = "Ticker Symbol is mandatory and cannot be blank")
    private String tickerSymbol;

    @NotNull(message = "Start Date is mandatory and cannot be null")
    @Past(message = "Start Date cannot be current Date or in the future")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate startDate;

    @NotNull(message = "End Date is mandatory and cannot be null")
    @Past(message = "End Date cannot be current Date or in the future")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate endDate;

    public String getTickerSymbol() {
        return tickerSymbol;
    }

    public void setTickerSymbol(String tickerSymbol) {
        this.tickerSymbol = tickerSymbol;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        FundamentalPriceHistoryRequestVO that = (FundamentalPriceHistoryRequestVO) o;
        return Objects.equals(getTickerSymbol(), that.getTickerSymbol()) && Objects.equals(getStartDate(), that.getStartDate()) && Objects.equals(getEndDate(), that.getEndDate());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getTickerSymbol(), getStartDate(), getEndDate());
    }

    @Override
    public String toString() {
        return "FundamentalPriceHistoryRequestVO{" +
                "tickerSymbol='" + tickerSymbol + '\'' +
                ", startDate=" + startDate +
                ", endDate=" + endDate +
                '}';
    }
}
