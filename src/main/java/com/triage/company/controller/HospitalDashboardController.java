package com.triage.company.controller;

import com.triage.company.entities.Hospital;
import com.triage.company.entities.Patient;
import com.triage.company.repository.HospitalRepository;
import com.triage.company.repository.PatientRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/hospital/dashboard")
public class HospitalDashboardController {

    private final HospitalRepository hospitalRepository;
    private final PatientRepository patientRepository;

    public HospitalDashboardController(HospitalRepository hospitalRepository, 
                                       PatientRepository patientRepository) {
        this.hospitalRepository = hospitalRepository;
        this.patientRepository = patientRepository;
    }

    // 🏥 Show the hospital dashboard
    @GetMapping("/{id}")
    public String showDashboard(@PathVariable Long id, Model model) {
        Hospital hospital = hospitalRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Hospital not found with ID: " + id));

        List<Patient> patients = patientRepository.findAll().stream()
                .filter(p -> p.getAssignedHospital() != null && p.getAssignedHospital().getId().equals(id))
                .toList();

        model.addAttribute("hospital", hospital);
        model.addAttribute("patients", patients);
        return "hospital/dashboard"; // 👈 templates/hospital/dashboard.html
    }

    // 🩺 Optional: Update hospital info from dashboard form
    @PostMapping("/{id}/update")
    public String updateHospital(@PathVariable Long id,
                                 @RequestParam int capacity,
                                 @RequestParam int occupied) {
        Hospital hospital = hospitalRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Hospital not found with ID: " + id));
        hospital.setCapacity(capacity);
        hospital.setOccupied(occupied);
        hospitalRepository.save(hospital);
        return "redirect:/hospital/dashboard/" + id;
    }
}
