package com.triage.company.services;

import com.triage.company.entities.Patient;
import com.triage.company.entities.TriageCategory;
import com.triage.company.repository.PatientRepository;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class PatientService {

    private final PatientRepository patientRepository;
    private final HospitalAssignmentService hospitalAssignmentService;
    private final SimpMessagingTemplate messagingTemplate;

    public PatientService(PatientRepository patientRepository,
                          HospitalAssignmentService hospitalAssignmentService,
                          SimpMessagingTemplate messagingTemplate) {
        this.patientRepository = patientRepository;
        this.hospitalAssignmentService = hospitalAssignmentService;
        this.messagingTemplate = messagingTemplate;
    }

    // ✅ Register a new patient and auto-assign hospital
    @Transactional
    public Patient registerPatient(Patient patient) {
        Patient savedPatient = patientRepository.save(patient);

        // Notify responders about new registration
        messagingTemplate.convertAndSend("/topic/patients", getAll());
        messagingTemplate.convertAndSend("/topic/responder-popup",
                "✅ Patient " + savedPatient.getName() + " registered successfully! Awaiting hospital assignment...");

        // Auto-assign hospital
        hospitalAssignmentService.assignHospitalToPatient(savedPatient);

        return savedPatient;
    }

    // ✅ Update vitals and/or triage (from responder dashboard)
    @Transactional
    public Patient updateVitalsAndTriage(Long patientId, String vitals, String triage) {
        Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() -> new RuntimeException("Patient not found with ID: " + patientId));

        if (vitals != null && !vitals.isBlank()) {
            patient.setVitals(vitals);
        }

        if (triage != null && !triage.isBlank()) {
            try {
                patient.setTriage(TriageCategory.valueOf(triage));
            } catch (IllegalArgumentException e) {
                throw new RuntimeException("Invalid triage category: " + triage);
            }
        }

        // Update timestamp for audit trail
        patient.setTimestamp(Instant.now());

        // 👇 Force Hibernate to persist the changes
        Patient updated = patientRepository.save(patient);

        // Notify WebSocket subscribers about update
        messagingTemplate.convertAndSend("/topic/patients", getAll());

        return updated;
    }

    // ✅ Fetch all patients
    public List<Patient> getAll() {
        return patientRepository.findAll();
    }

    public Patient getPatientById(Long id) {
        return patientRepository.findById(id).orElse(null);
    }

    public void deletePatient(Long id) {
        patientRepository.deleteById(id);
        messagingTemplate.convertAndSend("/topic/patients", getAll());
    }
}
