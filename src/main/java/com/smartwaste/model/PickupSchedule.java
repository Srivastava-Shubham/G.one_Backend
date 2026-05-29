package com.smartwaste.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "pickup_schedules")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PickupSchedule {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(nullable = false)
    private String centerName;

    @Column(nullable = false)
    private LocalDateTime pickupDate;

    // Scheduled / Completed / Cancelled
    private String status = "Scheduled";

    private LocalDateTime createdAt = LocalDateTime.now();

    // Link schedule to the user who booked it
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id")
    private User user;
}
