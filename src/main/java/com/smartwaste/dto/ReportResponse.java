package com.smartwaste.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ReportResponse {
    private String id;
    private String description;
    private Double latitude;
    private Double longitude;
    private String photoPath;
    private String status;
    private String assignedCenter;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime createdAt;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime assignedAt;

    private String username;   // just the name, not full user object
    private int userPoints;    // user's total points at time of fetch
}