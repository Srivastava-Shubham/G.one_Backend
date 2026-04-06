package com.smartwaste.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class PickupStatusRequest {
    @NotBlank public String status; // "Completed" or "Cancelled"
}
