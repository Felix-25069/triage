package com.triage.company.services;

import com.triage.company.entities.morgue;
import com.triage.company.entities.Patient;
import com.triage.company.repository.morguerepository;
import com.triage.company.repository.PatientRepository;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

/**
 *  Service responsible for managing Morgue assignments, updates, and data sync.
 */
@Service
public class MorgueService {

    private final morguerepository morgueRepository;
    private final PatientRepository patientRepository;
    private final SimpMessagingTemplate messagingTemplate;

    public MorgueService(morguerepository morgueRepository,
                         PatientRepository patientRepository,
                         SimpMessagingTemplate messagingTemplate) {
        this.morgueRepository = morgueRepository;
        this.patientRepository = patientRepository;
        this.messagingTemplate = messagingTemplate;
    }

    // ========================================================================
    // 🧭 Assign Deceased Patients
    // ========================================================================

    /**
     * ⚰️ Assign a deceased (BLACK triage) patient to the nearest available morgue.
     */
    @Transactional
    public void assignToNearestMorgue(Patient patient) {
        if (patient.getGpsLat() == null || patient.getGpsLng() == null) {
            System.out.println("⚠️ Patient " + patient.getName() + " has no GPS data — cannot assign to morgue.");
            return;
        }

        List<morgue> morgues = morgueRepository.findAll();
        if (morgues.isEmpty()) {
            System.out.println("❌ No morgues available in the system!");
            return;
        }

        morgue bestMorgue = morgues.stream()
                .filter(morgue::hasCapacity)
                .min(Comparator.comparingDouble(m -> m.distanceTo(patient.getGpsLat(), patient.getGpsLng())))
                .orElse(null);

        if (bestMorgue == null) {
            System.out.println("⚠️ No morgue with available capacity found for " + patient.getName());
            return;
        }

        // ✅ Assign patient
        patient.setStatus("Transferred to " + bestMorgue.getName());
        patientRepository.save(patient);

        // ✅ Update morgue capacity
        bestMorgue.setOccupied(bestMorgue.getOccupied() + 1);
        morgueRepository.save(bestMorgue);

        // ✅ Send update to commander dashboard
        messagingTemplate.convertAndSend("/topic/patients", patientRepository.findAll());
        messagingTemplate.convertAndSend("/topic/morgues", morgueRepository.findAll());

        System.out.println("✅ Deceased patient " + patient.getName() +
                " assigned to morgue → " + bestMorgue.getName());
    }

    // ========================================================================
    // ⚙️ Capacity Management
    // ========================================================================

    /**
     * Update morgue capacity or occupied values.
     */
    @Transactional
    public void updateCapacity(Long id, Integer capacity, Integer occupied) {
        var morgue = morgueRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("❌ Morgue not found with ID " + id));

        morgue.setCapacity(capacity);
        morgue.setOccupied(occupied);
        morgueRepository.save(morgue);

        // Notify commander dashboards
        messagingTemplate.convertAndSend("/topic/morgues", morgueRepository.findAll());
        System.out.println("📊 Morgue updated: " + morgue.getName());
    }

    // ========================================================================
    // 📡 Data Access Helpers
    // ========================================================================

    public List<morgue> getAllMorgues() {
        return morgueRepository.findAll();
    }

    public morgue getMorgueById(Long id) {
        return morgueRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Morgue not found with ID: " + id));
    }
}
