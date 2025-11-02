package com.triage.company.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import java.util.List;

@Entity
@Table(name = "hospitals")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Hospital {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    private Double latitude;
    private Double longitude;
    private int capacity;
    private int occupied;

    @Column(name = "has_icu", nullable = false)
    private boolean hasIcu; // ✅ renamed for consistent getter/setter

    @Column(name = "has_surgery", nullable = false)
    private boolean hasSurgery;

    @Column(name = "has_burn_unit", nullable = false)
    private boolean hasBurnUnit;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    @JsonIgnore
    private User user;

    @JsonIgnore
    @OneToMany(mappedBy = "assignedHospital", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Patient> patients;

    public Hospital() {}

    public Hospital(String name, double latitude, double longitude,
                    int capacity, int occupied,
                    boolean hasIcu, boolean hasSurgery, boolean hasBurnUnit) {
        this.name = name;
        this.latitude = latitude;
        this.longitude = longitude;
        this.capacity = capacity;
        this.occupied = occupied;
        this.hasIcu = hasIcu;
        this.hasSurgery = hasSurgery;
        this.hasBurnUnit = hasBurnUnit;
    }

    // ✅ Distance calculation (Haversine formula)
    public double distanceTo(Double targetLat, Double targetLng) {
        if (latitude == null || longitude == null || targetLat == null || targetLng == null) {
            return Double.MAX_VALUE;
        }
        double R = 6371.0;
        double latDistance = Math.toRadians(targetLat - latitude);
        double lonDistance = Math.toRadians(targetLng - longitude);
        double a = Math.sin(latDistance / 2) * Math.sin(latDistance / 2)
                + Math.cos(Math.toRadians(latitude)) * Math.cos(Math.toRadians(targetLat))
                * Math.sin(lonDistance / 2) * Math.sin(lonDistance / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return R * c;
    }

    // Utility methods
    public boolean hasCapacity() {
        return occupied < capacity;
    }

    public void incrementOccupied() {
        if (occupied < capacity) this.occupied++;
    }

    public void decrementOccupied() {
        if (occupied > 0) this.occupied--;
    }

    public int getAvailableBeds() {
        return capacity - occupied;
    }

    // ✅ Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Double getLatitude() { return latitude; }
    public void setLatitude(Double latitude) { this.latitude = latitude; }

    public Double getLongitude() { return longitude; }
    public void setLongitude(Double longitude) { this.longitude = longitude; }

    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) { this.capacity = capacity; }

    public int getOccupied() { return occupied; }
    public void setOccupied(int occupied) { this.occupied = occupied; }

    public boolean isHasIcu() { return hasIcu; } // ✅ correct name
    public void setHasIcu(boolean hasIcu) { this.hasIcu = hasIcu; }

    public boolean isHasSurgery() { return hasSurgery; }
    public void setHasSurgery(boolean hasSurgery) { this.hasSurgery = hasSurgery; }

    public boolean isHasBurnUnit() { return hasBurnUnit; }
    public void setHasBurnUnit(boolean hasBurnUnit) { this.hasBurnUnit = hasBurnUnit; }

    public List<Patient> getPatients() { return patients; }
    public void setPatients(List<Patient> patients) { this.patients = patients; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    @Override
    public String toString() {
        return "Hospital{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", capacity=" + capacity +
                ", occupied=" + occupied +
                ", hasIcu=" + hasIcu +
                ", hasSurgery=" + hasSurgery +
                ", hasBurnUnit=" + hasBurnUnit +
                '}';
    }
}
