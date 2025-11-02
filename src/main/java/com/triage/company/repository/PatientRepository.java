package com.triage.company.repository;

import com.triage.company.entities.Hospital;
import com.triage.company.entities.Patient;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PatientRepository extends JpaRepository<Patient, Long> {
    Optional<Patient> findByQrCodeId(String qrCodeId);
    List<Patient> findByAssignedHospital(Hospital hospital);
}
