package com.triage.company.controller;

import com.triage.company.entities.Patient;
import com.triage.company.entities.Hospital;
import com.triage.company.entities.morgue;
import com.triage.company.services.PatientService;
import com.triage.company.services.HospitalService;
import com.triage.company.services.MorgueService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class ApiController {

    private final PatientService patientService;
    private final HospitalService hospitalService;
    private final MorgueService morgueService;

    public ApiController(PatientService patientService,
                         HospitalService hospitalService,
                         MorgueService morgueService) {
        this.patientService = patientService;
        this.hospitalService = hospitalService;
        this.morgueService = morgueService;
    }

    // 👩‍⚕️ Patients
    @GetMapping("/patients")
    public List<Patient> getAllPatients() {
        return patientService.getAll();
    }

    // 🏥 Hospitals
    @GetMapping("/hospitals")
    public List<Hospital> getAllHospitals() {
        return hospitalService.getAllHospitals();
    }

    // ⚰️ Morgues
    @GetMapping("/morgues")
    public List<morgue> getAllMorgues() {
        return morgueService.getAllMorgues();
    }
}
