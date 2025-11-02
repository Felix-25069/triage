package com.triage.company.controller;

import com.triage.company.entities.Hospital;
import com.triage.company.entities.Patient;
import com.triage.company.entities.TriageCategory;
import com.triage.company.entities.User;
import com.triage.company.repository.PatientRepository;
import com.triage.company.repository.UserRepository;
import com.triage.company.services.HospitalService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@Controller
@RequestMapping("/hospital")
public class HospitalController {

    private final HospitalService hospitalService;
    private final PatientRepository patientRepository;
    private final UserRepository userRepository;

    public HospitalController(HospitalService hospitalService,
                              PatientRepository patientRepository,
                              UserRepository userRepository) {
        this.hospitalService = hospitalService;
        this.patientRepository = patientRepository;
        this.userRepository = userRepository;
    }

    // ==================== DASHBOARD ====================
    @GetMapping
    public String hospitalDashboard(Model model, Principal principal) {
        String username = principal.getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + username));

        Hospital hospital = hospitalService.getHospitalById(user.getHospital().getId())
                .orElseThrow(() -> new IllegalArgumentException("Hospital not found for user: " + username));

        List<Patient> assignedPatients = patientRepository.findAll().stream()
                .filter(p -> p.getAssignedHospital() != null &&
                        p.getAssignedHospital().getId().equals(hospital.getId()))
                .filter(p -> p.getTriage() != null &&
                        !p.getTriage().name().equalsIgnoreCase("BLACK"))
                .toList();

        model.addAttribute("hospital", hospital);
        model.addAttribute("patients", assignedPatients);
        return "hospital"; // templates/hospital.html
    }

    // ==================== UPDATE CAPACITY ====================
    @PostMapping("/{id}/update")
    public String updateCapacity(@PathVariable Long id,
                                 @RequestParam Integer capacity,
                                 @RequestParam Integer occupied) {
        hospitalService.updateCapacity(id, capacity, occupied);
        return "redirect:/hospital";
    }

    // ==================== ADMIT PATIENT ====================
    @PostMapping("/patient/{id}/admit")
    public String admitPatient(@PathVariable Long id, Principal principal) {
        String username = principal.getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        Hospital hospital = user.getHospital();

        patientRepository.findById(id).ifPresent(patient -> {
            if (hospital.getOccupied() >= hospital.getCapacity()) {
                throw new IllegalStateException("Hospital is full!");
            }

            // Assign to the appropriate unit
            TriageCategory triage = patient.getTriage();

            if (triage == TriageCategory.RED && hospital.isHasIcu()) {
                patient.setStatus("Admitted to ICU");
            } else if (triage == TriageCategory.YELLOW && hospital.isHasSurgery()) {
                patient.setStatus("Admitted to Surgery");
            } else if (triage == TriageCategory.GREEN) {
                patient.setStatus("Admitted to General Ward");
            } else {
                patient.setStatus("Awaiting Resources");
            }

            patient.setAssignedHospital(hospital);
            hospital.setOccupied(hospital.getOccupied() + 1);
            hospitalService.saveHospital(hospital);
            patientRepository.save(patient);
        });

        return "redirect:/hospital";
    }

    // ==================== DISCHARGE PATIENT ====================
    @PostMapping("/patient/{id}/discharge")
    public String dischargePatient(@PathVariable Long id) {
        patientRepository.findById(id).ifPresent(p -> {
            Hospital hospital = p.getAssignedHospital();
            if (hospital != null && hospital.getOccupied() > 0) {
                hospital.setOccupied(hospital.getOccupied() - 1);
                hospitalService.saveHospital(hospital);
            }
            p.setAssignedHospital(null);
            p.setStatus("Discharged");
            patientRepository.save(p);
        });
        return "redirect:/hospital";
    }
}
