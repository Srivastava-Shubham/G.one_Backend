package com.smartwaste.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Entity
@Table(name = "waste_centers")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class WasteCenter {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(nullable = false)
    private String name;

    // Recycling / Biogas / W-to-E / Scrap Shop
    private String type;

    private String address;
    private double latitude;
    private double longitude;
    private String phone;
    private boolean active = true;
}
