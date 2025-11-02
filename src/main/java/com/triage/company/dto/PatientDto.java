package com.triage.company.dto;
public record PatientDto(
        Long id,
        String triage,
        Double gpsLat,
        Double gpsLng,
        String qrUrl
) {}
