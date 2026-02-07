package io.endeavour.stocks.entity.stocks;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

import java.util.Objects;

@Entity
@Table(name = "subsector_lookup", schema = "endeavour")
public class Subsector {

    @Column(name = "subsector_id")
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int subsectorId;

    @Column(name = "subsector_name")
    private String subsectorName;

    @ManyToOne
    @JsonIgnore
    @JoinColumn(name = "sector_id")
    private Sector sector;

    public int getSubsectorId() {
        return subsectorId;
    }

    public void setSubsectorId(int subsectorId) {
        this.subsectorId = subsectorId;
    }

    public String getSubsectorName() {
        return subsectorName;
    }

    public void setSubsectorName(String subsectorName) {
        this.subsectorName = subsectorName;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Subsector subsector = (Subsector) o;
        return subsectorId == subsector.subsectorId;
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(subsectorId);
    }

    @Override
    public String toString() {
        return "Subsector{" +
                "subsectorId=" + subsectorId +
                ", subsectorName='" + subsectorName + '\'' +
                '}';
    }
}
