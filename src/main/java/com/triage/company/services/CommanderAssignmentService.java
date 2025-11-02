package com.triage.company.services;

import com.triage.company.entities.Hospital;
import com.triage.company.entities.morgue;
import com.triage.company.entities.Patient;
import com.triage.company.entities.TriageCategory;
import com.triage.company.repository.HospitalRepository;
import com.triage.company.repository.morguerepository;
import com.triage.company.repository.PatientRepository;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

@Service
public class CommanderAssignmentService {

    private final HospitalRepository hospitalRepository;
    private final morguerepository morgueRepository;
    private final PatientRepository patientRepository;
    private final SimpMessagingTemplate messagingTemplate;

    public CommanderAssignmentService(HospitalRepository hospitalRepository,
                                      morguerepository morgueRepository,
                                      PatientRepository patientRepository,
                                      SimpMessagingTemplate messagingTemplate) {
        this.hospitalRepository = hospitalRepository;
        this.morgueRepository = morgueRepository;
        this.patientRepository = patientRepository;
        this.messagingTemplate = messagingTemplate;
    }

    @Transactional
    public void assignToNearestFacility(Patient patient) {
        if (patient.getGpsLat() == null || patient.getGpsLng() == null) {
            System.out.println("⚠️ Patient " + patient.getName() + " has no GPS data. Cannot assign facility.");
            return;
        }

        // ⚫ Deceased patients → nearest morgue
        if (patient.getTriage() == TriageCategory.BLACK) {
            assignToNearestMorgue(patient);
        } else {
            assignToNearestHospital(patient);
        }
    }

    private void assignToNearestMorgue(Patient patient) {
        List<morgue> morgues = morgueRepository.findAll();

        morgue nearestMorgue = morgues.stream()
                .filter(morgue::hasCapacity)
                .min(Comparator.comparingDouble(m -> m.distanceTo(patient.getGpsLat(), patient.getGpsLng())))
                .orElse(null);

        if (nearestMorgue == null) {
            System.out.println("⚠️ No morgue available for deceased patient " + patient.getName());
            return;
        }

        patient.setAssignedMorgue(nearestMorgue);
        patient.setStatus("Transferred to morgue: " + nearestMorgue.getName());
        patientRepository.save(patient);

        nearestMorgue.setOccupied(nearestMorgue.getOccupied() + 1);
        morgueRepository.save(nearestMorgue);

        String popupMessage = String.format(
                "⚫ Deceased patient %s has been respectfully transferred to %s.",
                patient.getName(), nearestMorgue.getName()
        );
        messagingTemplate.convertAndSend("/topic/responder-popup", popupMessage);

        System.out.println("⚫ Assigned " + patient.getName() + " → Morgue: " + nearestMorgue.getName());
        System.out.println("📩 Popup sent: " + popupMessage);
    }

    public void assignToNearestHospital(Patient patient) {
        List<Hospital> hospitals = hospitalRepository.findAll();

        Hospital bestHospital = hospitals.stream()
                .filter(Hospital::hasCapacity)
                .filter(h -> matchesResources(h, patient.getTriage()))
                .min(Comparator.comparingDouble(h -> h.distanceTo(patient.getGpsLat(), patient.getGpsLng())))
                .orElse(null);

        if (bestHospital == null) {
            System.out.println("⚠️ No suitable hospital found for " + patient.getName());
            return;
        }

        patient.setAssignedHospital(bestHospital);
        patient.setStatus("Assigned to hospital: " + bestHospital.getName());
        patientRepository.save(patient);

        bestHospital.setOccupied(bestHospital.getOccupied() + 1);
        hospitalRepository.save(bestHospital);

        String popupMessage = String.format(
                "👋 Hello %s, based on your condition you have been assigned to %s. Wish you a quick recovery!",
                patient.getName(), bestHospital.getName()
        );

        messagingTemplate.convertAndSend("/topic/responder-popup", popupMessage);

        System.out.println("✅ Assigned " + patient.getName() + " → Hospital: " + bestHospital.getName());
        System.out.println("📩 Popup sent: " + popupMessage);
    }

    private boolean matchesResources(Hospital h, TriageCategory triage) {
        return switch (triage) {
            case RED -> h.isHasIcu() || h.isHasSurgery();
            case YELLOW -> h.isHasSurgery() || h.isHasBurnUnit();
            case GREEN -> true;
            case BLACK -> false; // handled separately
        };
    }
}
