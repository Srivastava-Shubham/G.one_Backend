package com.smartwaste.controller;

import com.smartwaste.dto.ReportResponse;
import com.smartwaste.model.Report;
import com.smartwaste.model.User;
import com.smartwaste.repository.ReportRepository;
import com.smartwaste.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final ReportRepository reportRepository;
    private final UserRepository userRepository;

    // GET /api/user/reports
    @GetMapping("/reports")
    public ResponseEntity<List<ReportResponse>> getUserReports(
            @AuthenticationPrincipal UserDetails userDetails) {

        User user = userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<ReportResponse> result = reportRepository
                .findByUserOrderByCreatedAtDesc(user)
                .stream()
                .map(r -> toDto(r, user))
                .collect(Collectors.toList());

        return ResponseEntity.ok(result);
    }

    private ReportResponse toDto(Report r, User user) {
        ReportResponse dto = new ReportResponse();
        dto.setId(r.getId());
        dto.setDescription(r.getDescription());
        dto.setLatitude(r.getLatitude());
        dto.setLongitude(r.getLongitude());
        dto.setPhotoPath(r.getPhotoPath());
        dto.setStatus(r.getStatus());
        dto.setAssignedCenter(r.getAssignedCenter());
        dto.setCreatedAt(r.getCreatedAt());
        dto.setAssignedAt(r.getAssignedAt());
        dto.setUsername(user.getUsername());
        dto.setUserPoints(user.getPoints());
        return dto;
    }
}