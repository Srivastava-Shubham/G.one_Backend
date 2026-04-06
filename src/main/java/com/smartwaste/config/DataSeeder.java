package com.smartwaste.config;

import com.smartwaste.model.WasteCenter;
import com.smartwaste.repository.WasteCenterRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

// CommandLineRunner runs once when the app starts
@Configuration
@RequiredArgsConstructor
public class DataSeeder {

    @Bean
    public CommandLineRunner seedCenters(WasteCenterRepository repo) {
        return args -> {
            // Only seed if table is empty (prevents duplicate data on restart)
            if (repo.count() == 0) {
                repo.saveAll(List.of(
                    new WasteCenter(null, "Recycling Center A", "Recycling",
                        "Sector 5, Gurugram", 28.4590, 77.0270, "080-1234-0001", true),
                    new WasteCenter(null, "Biogas Plant B", "Biogas",
                        "Energy Park Road, Delhi", 28.6150, 77.2100, "080-1234-0002", true),
                    new WasteCenter(null, "Waste-to-Energy Plant C", "W-to-E",
                        "Industrial Estate, Gurugram", 28.4605, 77.0280, "080-1234-0003", true),
                    new WasteCenter(null, "Scrap Shop D", "Scrap Shop",
                        "Old Market Road, Delhi", 28.6145, 77.2080, "080-1234-0004", true)
                ));
                System.out.println("✅ Waste centers seeded.");
            }
        };
    }
}
