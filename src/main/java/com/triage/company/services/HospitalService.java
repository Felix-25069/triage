package com.triage.company.services;

import com.triage.company.entities.Hospital;
import com.triage.company.repository.HospitalRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class HospitalService {

    private final HospitalRepository hospitalRepository;

    public HospitalService(HospitalRepository hospitalRepository) {
        this.hospitalRepository = hospitalRepository;
    }

    // Fetch hospital by ID
    public Optional<Hospital> getHospitalById(Long id) {
        return hospitalRepository.findById(id);
    }

    // Fetch all hospitals
    public List<Hospital> getAllHospitals() {
        return hospitalRepository.findAll();
    }

    // Update hospital capacity
    public void updateCapacity(Long id, Integer capacity, Integer occupied) {
        Hospital hospital = hospitalRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Hospital not found: " + id));
        hospital.setCapacity(capacity);
        hospital.setOccupied(occupied);
        hospitalRepository.save(hospital);
    }

	public void saveHospital(Hospital hospital) {
		hospitalRepository.save(hospital);
		
	}
}
