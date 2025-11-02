package com.triage.company.listener;

import com.triage.company.entities.Patient;
import com.triage.company.events.PatientCreatedEvent;
import com.triage.company.services.CommanderAssignmentService;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

@Component
public class PatientAssignmentListener {

    private final CommanderAssignmentService assignmentService;
    private final SimpMessagingTemplate messagingTemplate;

    public PatientAssignmentListener(CommanderAssignmentService assignmentService,
                                     SimpMessagingTemplate messagingTemplate) {
        this.assignmentService = assignmentService;
        this.messagingTemplate = messagingTemplate;
    }

    @EventListener
    public void handlePatientCreated(PatientCreatedEvent event) {
        Patient patient = event.getPatient();
        assignmentService.assignToNearestHospital(patient);

        // Broadcast updated patient list after auto-assignment
        messagingTemplate.convertAndSend("/topic/patients", "update");
    }
}
