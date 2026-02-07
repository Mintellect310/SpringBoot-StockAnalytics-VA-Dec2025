package io.endeavour.stocks.entity.stocks;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

import java.util.Objects;

@Entity
@Table(name = "subsector_lookup", schema = "endeavour")
public class SubSector {

    @Id
    @Column(name = "subsector_id")
//    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int subSectorID;

    @Column(name = "subsector_name")
    private String subSectorName;

    @ManyToOne
    @JoinColumn(name = "sector_id")
    @JsonIgnore
    Sector sector;

    public Sector getSector() {
        return sector;
    }

    public void setSector(Sector sector) {
        this.sector = sector;
    }

    public int getSubSectorID() {
        return subSectorID;
    }

    public void setSubSectorID(int subSectorID) {
        this.subSectorID = subSectorID;
    }

    public String getSubSectorName() {
        return subSectorName;
    }

    public void setSubSectorName(String subSectorName) {
        this.subSectorName = subSectorName;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        SubSector subSector = (SubSector) o;
        return getSubSectorID() == subSector.getSubSectorID();
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(getSubSectorID());
    }

    @Override
    public String toString() {
        return "SubSector{" +
                "subSectorID=" + subSectorID +
                ", subSectorName='" + subSectorName + '\'' +
                '}';
    }
}
