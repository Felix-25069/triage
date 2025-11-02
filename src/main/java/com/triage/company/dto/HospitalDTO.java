package com.triage.company.dto;


public class HospitalDTO {
    private String name;
    private Double lat;
    private Double lng;
    private Integer capacity;
    private Integer currentLoad;
    private String contact;

    public HospitalDTO() {}

    // getters/setters
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Double getLat() { return lat; }
    public void setLat(Double lat) { this.lat = lat; }

    public Double getLng() { return lng; }
    public void setLng(Double lng) { this.lng = lng; }

    public Integer getCapacity() { return capacity; }
    public void setCapacity(Integer capacity) { this.capacity = capacity; }

    public Integer getCurrentLoad() { return currentLoad; }
    public void setCurrentLoad(Integer currentLoad) { this.currentLoad = currentLoad; }

    public String getContact() { return contact; }
    public void setContact(String contact) { this.contact = contact; }
}

