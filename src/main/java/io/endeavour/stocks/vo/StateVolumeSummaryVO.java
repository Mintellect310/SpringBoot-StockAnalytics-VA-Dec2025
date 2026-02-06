package io.endeavour.stocks.vo;

import java.math.BigDecimal;
import java.util.Objects;

public class StateVolumeSummaryVO {
    private BigDecimal volume;

    public StateVolumeSummaryVO(BigDecimal volume) {
        this.volume = volume;
    }

    public BigDecimal getVolume() {
        return volume;
    }

    public StateVolumeSummaryVO add(StateVolumeSummaryVO other) {
        return new StateVolumeSummaryVO(this.getVolume().add(other.getVolume()));
    }

    @Override
    public String toString() {
        return "StateVolumeSummaryVO{" +
                "volume=" + volume +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        StateVolumeSummaryVO that = (StateVolumeSummaryVO) o;
        return Objects.equals(volume, that.volume);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(volume);
    }
}
