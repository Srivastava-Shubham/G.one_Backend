package com.smartwaste;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// This ONE annotation sets up your entire Spring Boot app
@SpringBootApplication
public class SmartWasteApplication {
    public static void main(String[] args) {
        SpringApplication.run(SmartWasteApplication.class, args);
    }
}
