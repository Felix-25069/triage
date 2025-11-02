package com.triage.company.config;

import com.triage.company.entities.morgue;
import com.triage.company.repository.morguerepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MorgueDataLoader {

    @Bean
    CommandLineRunner loadMorgueData(morguerepository morgueRepository) {
        return args -> {
            if (morgueRepository.count() == 0) {
                morgue m1 = new morgue();
                m1.setName("Central City Morgue");
                m1.setLatitude(12.9716);
                m1.setLongitude(77.5946);
                m1.setCapacity(20);
                m1.setOccupied(5);

                morgue m2 = new morgue();
                m2.setName("Eastside Mortuary");
                m2.setLatitude(12.9850);
                m2.setLongitude(77.6100);
                m2.setCapacity(15);
                m2.setOccupied(3);

                morgue m3 = new morgue();
                m3.setName("North District Morgue");
                m3.setLatitude(13.0050);
                m3.setLongitude(77.5800);
                m3.setCapacity(25);
                m3.setOccupied(10);

                morgueRepository.save(m1);
                morgueRepository.save(m2);
                morgueRepository.save(m3);

                System.out.println("✅ Sample morgue data loaded into database.");
            } else {
                System.out.println("ℹ️ Morgue data already exists. Skipping preload.");
            }
        };
    }
}
