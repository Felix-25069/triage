package com.triage.company.controller;

import com.triage.company.entities.morgue;
import com.triage.company.entities.Patient;
import com.triage.company.repository.morguerepository;
import com.triage.company.repository.PatientRepository;
import com.triage.company.services.MorgueService;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * ⚰️ Handles both web (Thymeleaf) and REST API requests for Morgues.
 */
@Controller
@RequestMapping("/morgue")
public class MorgueController {

    private final morguerepository morgueRepository;
    private final PatientRepository patientRepository;
    private final MorgueService morgueService;

    public MorgueController(morguerepository morgueRepository,
                            PatientRepository patientRepository,
                            MorgueService morgueService) {
        this.morgueRepository = morgueRepository;
        this.patientRepository = patientRepository;
        this.morgueService = morgueService;
    }

    // ========================================================================
    // 🌐 WEB DASHBOARD (Thymeleaf)
    // ========================================================================

    /**
     * ⚰️ Morgue Dashboard — show this morgue and its assigned deceased patients.
     */
    @GetMapping("/{id}")
    public String dashboard(@PathVariable Long id, Model model) {
        var morgue = morgueRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Morgue not found with ID " + id));

        // ✅ Filter deceased (BLACK) patients assigned to this morgue
        List<Patient> assignedDeceased = patientRepository.findAll().stream()
                .filter(p -> p.getAssignedHospital() != null && p.getAssignedHospital().getId().equals(id))
                .filter(p -> p.getTriage() != null && p.getTriage().name().equals("BLACK"))
                .toList();

        model.addAttribute("morgue", morgue);
        model.addAttribute("deceased", assignedDeceased);
        return "morgue"; // → points to templates/morgue.html
    }

    /**
     * ⚙️ Update morgue capacity and occupied count (via dashboard form)
     */
    @PostMapping("/{id}/update")
    public String updateCapacity(@PathVariable Long id,
                                 @RequestParam Integer capacity,
                                 @RequestParam Integer occupied) {
        morgueService.updateCapacity(id, capacity, occupied);
        return "redirect:/morgue/" + id;
    }

    // ========================================================================
    // 🧩 REST ENDPOINTS (for Commander Dashboard & GPS Map)
    // ========================================================================

    /**
     * 📡 Fetch all morgues (for map & capacity dashboard)
     * Example: GET /morgue/api/all
     */
    @GetMapping("/api/all")
    @ResponseBody
    public ResponseEntity<List<morgue>> getAllMorgues() {
        List<morgue> morgues = morgueRepository.findAll();
        if (morgues.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(morgues);
    }

    /**
     * 📡 Fetch single morgue by ID
     * Example: GET /morgue/api/5
     */
    @GetMapping("/api/{id}")
    @ResponseBody
    public ResponseEntity<morgue> getMorgueById(@PathVariable Long id) {
        return morgueRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * 📡 Update morgue capacity/occupied via API (used by commander tools)
     * Example: PUT /morgue/api/update/5
     */
    @PutMapping("/api/update/{id}")
    @ResponseBody
    public ResponseEntity<String> updateMorgueViaApi(
            @PathVariable Long id,
            @RequestParam Integer capacity,
            @RequestParam Integer occupied) {

        try {
            morgueService.updateCapacity(id, capacity, occupied);
            return ResponseEntity.ok("✅ Morgue updated successfully.");
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("❌ Update failed: " + e.getMessage());
        }
    }
}
