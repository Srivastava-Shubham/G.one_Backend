package com.smartwaste.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ReportRequest {
    @NotBlank public String description;
    public double latitude;
    public double longitude;
}
