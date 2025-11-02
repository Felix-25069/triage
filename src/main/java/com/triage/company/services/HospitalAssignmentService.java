package com.triage.company.services;

import com.triage.company.entities.Hospital;
import com.triage.company.entities.Patient;
import com.triage.company.entities.TriageCategory;
import com.triage.company.entities.morgue;
import com.triage.company.repository.HospitalRepository;
import com.triage.company.repository.PatientRepository;
import com.triage.company.repository.morguerepository;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

@Service
public class HospitalAssignmentService {

    private final HospitalRepository hospitalRepository;
    private final morguerepository morgueRepository;
    private final PatientRepository patientRepository;
    private final SimpMessagingTemplate messagingTemplate;

    public HospitalAssignmentService(HospitalRepository hospitalRepository,
                                     morguerepository morgueRepository,
                                     PatientRepository patientRepository,
                                     SimpMessagingTemplate messagingTemplate) {
        this.hospitalRepository = hospitalRepository;
        this.morgueRepository = morgueRepository;
        this.patientRepository = patientRepository;
        this.messagingTemplate = messagingTemplate;
    }

    /**
     * Automatically assign patient to nearest hospital or morgue
     */
    @Transactional
    public void assignHospitalToPatient(Patient patient) {
        if (patient == null) {
            System.out.println("❗ Skipping null patient assignment.");
            return;
        }

        if (patient.getGpsLat() == null || patient.getGpsLng() == null) {
            System.out.println("❗ Patient " + patient.getName() + " has no GPS location — skipping assignment");
            return;
        }

        //  If patient is deceased, assign to morgue
        if (patient.getTriage() == TriageCategory.BLACK) {
            assignToNearestMorgue(patient);
            return;
        }

        // 🏥 Otherwise, assign to nearest hospital
        List<Hospital> hospitals = hospitalRepository.findAll();
        if (hospitals.isEmpty()) {
            System.out.println("⚠️ No hospitals found in database!");
            return;
        }

        Hospital bestHospital = hospitals.stream()
                .filter(Hospital::hasCapacity)
                .filter(h -> matchesResources(h, patient.getTriage()))
                .min(Comparator.comparingDouble(h -> h.distanceTo(patient.getGpsLat(), patient.getGpsLng())))
                .orElse(null);

        if (bestHospital == null) {
            System.out.println("⚠️ No suitable hospital found for patient " + patient.getName());
            patient.setStatus("Awaiting available hospital...");
            patientRepository.save(patient);
            return;
        }

        // ✅ Assign hospital
        patient.setAssignedHospital(bestHospital);
        patient.setStatus("Assigned to hospital: " + bestHospital.getName());
        bestHospital.setOccupied(bestHospital.getOccupied() + 1);

        patientRepository.save(patient);
        hospitalRepository.save(bestHospital);

        // 🔔 Notify dashboards
        notifyDashboards(patient);

        System.out.println("🏥 Assigned " + patient.getName() + " → " + bestHospital.getName());
    }

    /**
     * Assign deceased patient to nearest morgue
     */
    @Transactional
    public void assignToNearestMorgue(Patient patient) {
        if (patient == null) return;

        List<morgue> morgues = morgueRepository.findAll();
        if (morgues.isEmpty()) {
            System.out.println("⚠️ No morgues found in database!");
            patient.setStatus("Awaiting available morgue...");
            patientRepository.save(patient);
            return;
        }

        morgue bestMorgue = morgues.stream()
                .filter(morgue::hasCapacity)
                .min(Comparator.comparingDouble(m -> m.distanceTo(patient.getGpsLat(), patient.getGpsLng())))
                .orElse(null);

        if (bestMorgue == null) {
            System.out.println("⚠️ All morgues full — cannot assign " + patient.getName());
            patient.setStatus("All morgues full — awaiting transfer...");
            patientRepository.save(patient);
            return;
        }

        // ✅ Assign morgue
        patient.setAssignedMorgue(bestMorgue);
        patient.setStatus("Transferred to morgue: " + bestMorgue.getName());
        bestMorgue.setOccupied(bestMorgue.getOccupied() + 1);

        patientRepository.save(patient);
        morgueRepository.save(bestMorgue);

        // 🔔 Notify dashboards
        notifyDashboards(patient);

        System.out.println("⚰️ Assigned deceased " + patient.getName() + " → " + bestMorgue.getName());
    }

    /**
     * Notify WebSocket subscribers (Commander + Responder dashboards)
     */
    private void notifyDashboards(Patient patient) {
        // Send popup (if defined)
        String popupMessage = patient.getAssignmentPopup();
        if (popupMessage != null && !popupMessage.isBlank()) {
            messagingTemplate.convertAndSend("/topic/responder-popup", popupMessage);
        }

        // Refresh patient list on all dashboards
        messagingTemplate.convertAndSend("/topic/patients", patientRepository.findAll());
    }

    /**
     * Match hospital resources to triage level
     */
    private boolean matchesResources(Hospital h, TriageCategory triage) {
        return switch (triage) {
            case RED -> h.isHasIcu() || h.isHasSurgery();
            case YELLOW -> h.isHasSurgery() || h.isHasBurnUnit();
            case GREEN, BLACK -> true;
        };
    }
}
