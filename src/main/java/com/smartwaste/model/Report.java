package com.smartwaste.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "reports")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Report {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(nullable = false)
    private String description;

    private double latitude;
    private double longitude;

    private String photoPath; // path to uploaded image file

    private String status = "PENDING"; // PENDING, IN_PROGRESS, RESOLVED

    private LocalDateTime createdAt = LocalDateTime.now();

    // Link each report to the user who created it
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;
}
