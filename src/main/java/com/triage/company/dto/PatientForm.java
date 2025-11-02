package com.triage.company.dto;

public class PatientForm {
    private String name;
    private Integer age;
    private String sex;
    private Double gpsLat;
    private Double gpsLng;
    private String injuries;

    // Match Patient entity field name
    private String vitals;

    // --- Getters and Setters ---
    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }

    public Integer getAge() {
        return age;
    }
    public void setAge(Integer age) {
        this.age = age;
    }

    public String getSex() {
        return sex;
    }
    public void setSex(String sex) {
        this.sex = sex;
    }

    public Double getGpsLat() {
        return gpsLat;
    }
    public void setGpsLat(Double gpsLat) {
        this.gpsLat = gpsLat;
    }

    public Double getGpsLng() {
        return gpsLng;
    }
    public void setGpsLng(Double gpsLng) {
        this.gpsLng = gpsLng;
    }

    public String getInjuries() {
        return injuries;
    }
    public void setInjuries(String injuries) {
        this.injuries = injuries;
    }

    public String getVitals() {
        return vitals;
    }
    public void setVitals(String vitals) {
        this.vitals = vitals;
    }
}
