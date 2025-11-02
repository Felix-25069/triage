package com.triage.company.listener;

import com.triage.company.entities.Patient;
import com.triage.company.services.HospitalAssignmentService;
import com.triage.company.repository.PatientRepository;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;
import java.util.Map;

@Controller
public class CommanderListener {

    private final HospitalAssignmentService hospitalAssignmentService;
    private final PatientRepository patientRepository;
    private final SimpMessagingTemplate messagingTemplate;

    public CommanderListener(HospitalAssignmentService hospitalAssignmentService,
                             PatientRepository patientRepository,
                             SimpMessagingTemplate messagingTemplate) {
        this.hospitalAssignmentService = hospitalAssignmentService;
        this.patientRepository = patientRepository;
        this.messagingTemplate = messagingTemplate;
    }

    /**
     * Called when commander clicks "Assign Hospital" from dashboard
     */
    @MessageMapping("/assignHospital")
    public void assignHospital(Map<String, Object> payload) {
        try {
            Long patientId = Long.valueOf(payload.get("patientId").toString());
            Patient patient = patientRepository.findById(patientId).orElse(null);

            if (patient == null) {
                System.out.println("⚠️ Patient not found for assignment: " + patientId);
                return;
            }

            // ✅ Assign hospital using your service
            hospitalAssignmentService.assignHospitalToPatient(patient);

            // ✅ Prepare clean JSON to send directly to responders
            if (patient.getAssignedHospital() != null) {
                Map<String, Object> message = Map.of(
                        "id", patient.getId(),
                        "name", patient.getName(),
                        "triage", patient.getTriage().toString(),
                        "assignedHospital", Map.of(
                                "id", patient.getAssignedHospital().getId(),
                                "name", patient.getAssignedHospital().getName()
                        )
                );

                // ✅ Send via WebSocket for responder popup
                messagingTemplate.convertAndSend("/topic/assignments", message);
                System.out.printf("📢 Broadcasted hospital assignment for %s to responders.%n", patient.getName());
            }

        } catch (Exception e) {
            System.err.println("❌ Error assigning hospital: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
