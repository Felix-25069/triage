package com.triage.company.controller;

import com.triage.company.entities.Patient;
import com.triage.company.entities.Hospital;
import com.triage.company.entities.morgue;
import com.triage.company.services.PatientService;
import com.triage.company.services.HospitalService;
import com.triage.company.services.MorgueService;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@CrossOrigin(origins = "*")
public class CommanderController {

    private final PatientService patientService;
    private final HospitalService hospitalService;
    private final MorgueService morgueService;
    private final SimpMessagingTemplate messagingTemplate;

    public CommanderController(PatientService patientService,
                               HospitalService hospitalService,
                               MorgueService morgueService,
                               SimpMessagingTemplate messagingTemplate) {
        this.patientService = patientService;
        this.hospitalService = hospitalService;
        this.morgueService = morgueService;
        this.messagingTemplate = messagingTemplate;
    }

    @GetMapping("/commander")
    public String commanderDashboard(Model model) {
        model.addAttribute("patients", patientService.getAll());
        model.addAttribute("hospitals", hospitalService.getAllHospitals());
        model.addAttribute("morgues", morgueService.getAllMorgues());
        return "commander";
    }

    // ========================================================================
    // 🌐 REST APIs for commander dashboard JS
    // ========================================================================
    @RestController
    @RequestMapping("/api/commander")
    @CrossOrigin(origins = "*")
    static class CommanderApi {

        private final PatientService patientService;
        private final HospitalService hospitalService;
        private final MorgueService morgueService;

        public CommanderApi(PatientService patientService,
                            HospitalService hospitalService,
                            MorgueService morgueService) {
            this.patientService = patientService;
            this.hospitalService = hospitalService;
            this.morgueService = morgueService;
        }

        @GetMapping("/patients")
        public List<Patient> getCommanderPatients() {
            return patientService.getAll();
        }

        @GetMapping("/hospitals")
        public List<Hospital> getCommanderHospitals() {
            return hospitalService.getAllHospitals();
        }

        @GetMapping("/morgues")
        public List<morgue> getCommanderMorgues() {
            return morgueService.getAllMorgues();
        }
    }

    // ========================================================================
    // 📡 WebSocket live updates
    // ========================================================================
    @MessageMapping("/patients-update")
    public void pushPatientUpdate() {
        messagingTemplate.convertAndSend("/topic/patients", patientService.getAll());
    }

    @MessageMapping("/hospitals-update")
    public void pushHospitalUpdate() {
        messagingTemplate.convertAndSend("/topic/hospitals", hospitalService.getAllHospitals());
    }

    @MessageMapping("/morgues-update")
    public void pushMorgueUpdate() {
        messagingTemplate.convertAndSend("/topic/morgues", morgueService.getAllMorgues());
    }
}
