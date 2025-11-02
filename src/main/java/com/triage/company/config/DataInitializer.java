package com.triage.company.config;

import com.triage.company.entities.Hospital;
import com.triage.company.entities.User;
import com.triage.company.entities.Role;
import com.triage.company.repository.HospitalRepository;
import com.triage.company.repository.UserRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class DataInitializer {

    private final HospitalRepository hospitalRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(HospitalRepository hospitalRepository,
                           UserRepository userRepository,
                           PasswordEncoder passwordEncoder) {
        this.hospitalRepository = hospitalRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @PostConstruct
    public void init() {
        System.out.println("🏥 Checking hospital data...");

        List<Hospital> existingHospitals = hospitalRepository.findAll();
        Map<String, Hospital> existingMap = new HashMap<>();
        existingHospitals.forEach(h -> existingMap.put(h.getName().toLowerCase(), h));

        String defaultPassword = passwordEncoder.encode("hospital123");

        // ✅ Define hospitals here
        Object[][] hospitals = new Object[][]{
                {"Kenyatta National Hospital", -1.3003, 36.8073, 2000, 0, true, true, true},
                {"Kisii Teaching and Referral Hospital", 0.5143, 35.2698, 1200, 0, true, true, true},
                {"Kenyatta University Teaching, Referral & Research Hospital", -1.1760, 36.9344, 650, 0, true, true, true},
                {"Nakuru Level 6 Teaching & Referral Hospital", -0.2870, 36.0660, 800, 0, true, true, true},
                {"Coast General Teaching & Referral Hospital", -4.0435, 39.6682, 750, 0, true, true, true},
                {"Kisumu County Referral Hospital", -0.0917, 34.7679, 500, 0, true, true, false},
                {"Meru Teaching and Referral Hospital", 0.0469, 37.6559, 550, 0, true, true, true},
                {"Garissa County Referral Hospital", -0.4569, 39.6583, 300, 0, true, true, false},
                {"Bungoma County Referral Hospital", 0.5675, 34.5606, 350, 0, false, true, false},
                {"Embu Level 5 Hospital", -0.5310, 37.4574, 270, 0, true, true, false},
                {"Machakos Level 5 Hospital", -1.5095, 37.2634, 400, 0, true, true, false},
                {"Thika Level 5 Hospital", -1.0396, 37.0853, 380, 0, true, true, false},
                {"Nyeri County Referral Hospital", -0.4201, 36.9476, 450, 0, true, true, false},
                {"Kericho County Referral Hospital", -0.3641, 35.2830, 300, 0, false, true, false},
                {"Kakamega County General Hospital", 0.2833, 34.7500, 320, 0, true, true, false},
                {"Kitale County Referral Hospital", 1.0154, 35.0062, 350, 0, false, true, false},
                {"Nyahururu County Hospital", 0.0420, 36.3700, 250, 0, false, true, false},
                {"Murang’a Level 5 Hospital", -0.7195, 37.1473, 400, 0, true, true, false},
                {"Isiolo County Referral Hospital", 0.3546, 37.5822, 220, 0, false, true, false},
                {"Narok County Referral Hospital", -1.0845, 35.8710, 250, 0, false, true, false},
                {"Aga Khan University Hospital", -1.2669, 36.8227, 400, 0, true, true, true},
                {"Nairobi Hospital", -1.2957, 36.8010, 350, 0, true, true, true},
                {"Mater Misericordiae Hospital", -1.3062, 36.8304, 250, 0, true, true, true},
                {"Riverside Medical Center", -1.2950, 36.8050, 100, 0, true, true, false},
                {"Mountainview Trauma Unit", -1.2500, 36.8500, 180, 0, true, true, true}
        };

        int addedCount = 0;

        for (Object[] h : hospitals) {
            String name = (String) h[0];
            if (!existingMap.containsKey(name.toLowerCase())) {
                createHospitalWithUser(name,
                        (double) h[1], (double) h[2],
                        (int) h[3], (int) h[4],
                        (boolean) h[5], (boolean) h[6], (boolean) h[7],
                        defaultPassword);
                addedCount++;
            }
        }

        System.out.println("✅ " + addedCount + " new hospitals added. Total now: " + hospitalRepository.count());
    }

    private void createHospitalWithUser(String name, double lat, double lon,
                                        int capacity, int occupied,
                                        boolean icu, boolean surgery, boolean burnUnit,
                                        String encodedPassword) {
        try {
            // Create hospital user
            String username = name.toLowerCase()
                    .replace(" ", "_")
                    .replace("&", "and")
                    .replaceAll("[^a-zA-Z0-9_]", "");
            if (userRepository.findByUsername(username).isPresent()) {
                System.out.println("⚠️ User already exists: " + username);
                return;
            }

            User user = new User();
            user.setUsername(username);
            user.setPassword(encodedPassword);
            user.setRole(Role.HOSPITAL); // ✅ uses enum
            userRepository.save(user);

            // Create hospital
            Hospital hospital = new Hospital();
            hospital.setName(name);
            hospital.setLatitude(lat);
            hospital.setLongitude(lon);
            hospital.setCapacity(capacity);
            hospital.setOccupied(occupied);
            hospital.setHasIcu(icu);
            hospital.setHasSurgery(surgery);
            hospital.setHasBurnUnit(burnUnit);

            hospitalRepository.save(hospital);

            // Link user ↔ hospital
            user.setHospital(hospital);
            userRepository.save(user);

            System.out.println("🏥 Created hospital + user: " + name);
        } catch (Exception e) {
            System.err.println("❌ Failed to create hospital: " + name + " → " + e.getMessage());
        }
    }
}
