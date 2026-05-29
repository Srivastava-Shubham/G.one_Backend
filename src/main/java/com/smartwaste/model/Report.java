package com.smartwaste.model;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.*;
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

    private Double latitude;
    private Double longitude;
    private String photoPath;

    @Column(nullable = false)
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime createdAt = LocalDateTime.now();

    // NEW: tracks where the report is in its lifecycle
    @Column(nullable = false)
    private String status = "Pending"; // Pending → Assigned → Resolved

    // NEW: which waste center admin assigned this report to
    private String assignedCenter;

    // NEW: when admin assigned it
    private LocalDateTime assignedAt;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
}
