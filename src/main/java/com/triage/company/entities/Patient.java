package com.triage.company.entities;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Entity
@Table(name = "patients")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Patient {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "qr_code_id", unique = true)
    private String qrCodeId;

    private String name;
    private Integer age;
    private String sex;

    @Column(columnDefinition = "TEXT")
    private String vitals;

    @Enumerated(EnumType.STRING)
    private TriageCategory triage;

    @Column(columnDefinition = "TEXT")
    private String injuries;

    private Double gpsLat;
    private Double gpsLng;

    // ✅ Existing hospital assignment
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "assigned_hospital_id", referencedColumnName = "id",
            foreignKey = @ForeignKey(name = "fk_patient_hospital"))
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private Hospital assignedHospital;

    // ✅ NEW: Morgue assignment for deceased (BLACK triage)
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "assigned_morgue_id", referencedColumnName = "id",
            foreignKey = @ForeignKey(name = "fk_patient_morgue"))
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private morgue assignedMorgue;

    @Column(length = 255)
    private String status = "Registered";

    private Instant timestamp;

    public Patient() {}

    @PrePersist
    public void prePersist() {
        if (this.timestamp == null) this.timestamp = Instant.now();
    }

    // ---------- Getters & Setters ----------
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

   // public String getQrCodeId() { return qrCodeId; }
    //public void setQrCodeId(String qrCodeId) { this.qrCodeId = qrCodeId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Integer getAge() { return age; }
    public void setAge(Integer age) { this.age = age; }

    public String getSex() { return sex; }
    public void setSex(String sex) { this.sex = sex; }

    public String getVitals() { return vitals; }
    public void setVitals(String vitals) { this.vitals = vitals; }

    @Transient
    public List<String> getVitalsList() {
        if (vitals == null || vitals.isBlank()) return List.of();
        return Arrays.stream(vitals.split("[,\\r?\\n]+"))
                     .map(String::trim)
                     .filter(s -> !s.isEmpty())
                     .collect(Collectors.toList());
    }

    public TriageCategory getTriage() { return triage; }
    public void setTriage(TriageCategory triage) { this.triage = triage; }

   // public String getInjuries() { return injuries; }
   // public void setInjuries(String injuries) { this.injuries = injuries; }

    public Double getGpsLat() { return gpsLat; }
    public void setGpsLat(Double gpsLat) { this.gpsLat = gpsLat; }

    public Double getGpsLng() { return gpsLng; }
    public void setGpsLng(Double gpsLng) { this.gpsLng = gpsLng; }

    public Hospital getAssignedHospital() { return assignedHospital; }
    public void setAssignedHospital(Hospital assignedHospital) { this.assignedHospital = assignedHospital; }

    public morgue getAssignedMorgue() { return assignedMorgue; }
    public void setAssignedMorgue(morgue assignedMorgue) { this.assignedMorgue = assignedMorgue; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Instant getTimestamp() { return timestamp; }
    public void setTimestamp(Instant timestamp) { this.timestamp = timestamp; }

    // ---------- Convenience Methods ----------
    @Transient
    public String getAssignedHospitalName() {
        return assignedHospital != null ? assignedHospital.getName() : "Unassigned";
    }

    @Transient
    public String getAssignedMorgueName() {
        return assignedMorgue != null ? assignedMorgue.getName() : "Unassigned";
    }

    @Transient
    public String getAssignmentPopup() {
        if (triage == TriageCategory.BLACK && assignedMorgue != null) {
            return String.format(
                " Dear team, based on the vitals analysis patient %s to be transported to %s (morgue).",
                name, assignedMorgue.getName()
            );
        } else if (assignedHospital != null) {
            return String.format(
                "👋 Hello %s, based on your condition you have been assigned to %s. Wish you a quick recovery!",
                name, assignedHospital.getName()
            );
        }
        return null;
    }

    @Override
    public String toString() {
        return "Patient{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", triage=" + triage +
                ", assignedHospital=" + getAssignedHospitalName() +
                ", assignedMorgue=" + getAssignedMorgueName() +
                ", status='" + status + '\'' +
                ", timestamp=" + timestamp +
                '}';
    }
}
