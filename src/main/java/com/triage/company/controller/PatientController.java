package com.triage.company.controller;

import com.triage.company.entities.Patient;
import com.triage.company.repository.PatientRepository;
import com.triage.company.services.HospitalAssignmentService;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@CrossOrigin(origins = "*")
public class PatientController {

    private final PatientRepository patientRepository;
    private final HospitalAssignmentService assignmentService;
    private final SimpMessagingTemplate messagingTemplate;

    public PatientController(PatientRepository patientRepository,
                             HospitalAssignmentService assignmentService,
                             SimpMessagingTemplate messagingTemplate) {
        this.patientRepository = patientRepository;
        this.assignmentService = assignmentService;
        this.messagingTemplate = messagingTemplate;
    }

    // 🧭 Load the Responder Dashboard
    @GetMapping("/responder")
    public String responderDashboard(Model model) {
        model.addAttribute("patients", patientRepository.findAll());
        return "responder"; // ✅ loads templates/responder.html
    }

    // 🩺 Register new patient (called by form POST)
    @PostMapping("/responder/register")
    public String registerPatient(@ModelAttribute Patient patient) {
        // Save patient
        Patient saved = patientRepository.save(patient);

        // Assign hospital or morgue automatically
        assignmentService.assignHospitalToPatient(saved);

        // Notify dashboards via WebSocket
        messagingTemplate.convertAndSend("/topic/patients", patientRepository.findAll());

        // Redirect with success toast message
        return "redirect:/responder?success=true";
    }
}
