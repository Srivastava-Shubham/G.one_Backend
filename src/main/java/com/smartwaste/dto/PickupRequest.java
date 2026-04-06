package com.smartwaste.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class PickupRequest {
    @NotBlank public String centerName;
    @NotBlank public String pickupDate; // ISO-8601: "2024-12-25T10:00:00"
}
