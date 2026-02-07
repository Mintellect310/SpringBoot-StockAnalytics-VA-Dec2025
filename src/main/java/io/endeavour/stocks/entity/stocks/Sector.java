package io.endeavour.stocks.entity.stocks;

import jakarta.persistence.*;

import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "sector_lookup", schema = "endeavour")
public class Sector {

    @Column(name = "sector_id")
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int sectorId;

    @Column(name = "sector_name")
    private String sectorName;

    @OneToMany(mappedBy = "sector", fetch = FetchType.EAGER)
    private List<Subsector> subsectorList;

    public int getSectorId() {
        return sectorId;
    }

    public String getSectorName() {
        return sectorName;
    }

    public void setSectorName(String sectorName) {
        this.sectorName = sectorName;
    }

    public List<Subsector> getSubsectorList() {
        return subsectorList;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Sector sector = (Sector) o;
        return Objects.equals(sectorId, sector.sectorId);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(sectorId);
    }

    @Override
    public String toString() {
        return "Sector{" +
                "sectorId='" + sectorId + '\'' +
                ", sectorName='" + sectorName + '\'' +
                '}';
    }
}
