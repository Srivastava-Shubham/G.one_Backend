package com.smartwaste.controller;

import com.smartwaste.dto.ReportRequest;
import com.smartwaste.model.Report;
import com.smartwaste.model.User;
import com.smartwaste.repository.ReportRepository;
import com.smartwaste.repository.UserRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.beans.factory.annotation.Value;

import java.io.IOException;
import java.nio.file.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ReportRepository reportRepository;
    private final UserRepository userRepository;

    @Value("${app.upload.dir}")
    private String uploadDir;

    // GET /api/reports
    // Returns all reports for the currently logged-in user
    // Flutter must send header: "Authorization: Bearer <token>"
    @GetMapping
    public ResponseEntity<List<Report>> getMyReports(
            @AuthenticationPrincipal UserDetails userDetails) {

        User user = getUser(userDetails);
        return ResponseEntity.ok(reportRepository.findByUserIdOrderByCreatedAtDesc(user.getId()));
    }

    // POST /api/reports
    // Submit a text report (no photo)
    @PostMapping
    public ResponseEntity<Report> submitReport(
            @Valid @RequestBody ReportRequest req,
            @AuthenticationPrincipal UserDetails userDetails) {

        User user = getUser(userDetails);
        Report report = new Report();
        report.setDescription(req.getDescription());
        report.setLatitude(req.getLatitude());
        report.setLongitude(req.getLongitude());
        report.setUser(user);
        return ResponseEntity.ok(reportRepository.save(report));
    }

    // POST /api/reports/with-photo
    // Submit a report WITH a photo (multipart/form-data)
    // Flutter sends: description, latitude, longitude, AND the image file
    @PostMapping("/with-photo")
    public ResponseEntity<Report> submitReportWithPhoto(
            @RequestParam("description") String description,
            @RequestParam("latitude") double latitude,
            @RequestParam("longitude") double longitude,
            @RequestParam(value = "photo", required = false) MultipartFile photo,
            @AuthenticationPrincipal UserDetails userDetails) throws IOException {

        User user = getUser(userDetails);
        String photoPath = null;

        if (photo != null && !photo.isEmpty()) {
            // Save photo to uploads/ folder
            Path uploadPath = Paths.get(uploadDir);
            Files.createDirectories(uploadPath);
            String filename = UUID.randomUUID() + "_" + photo.getOriginalFilename();
            Files.copy(photo.getInputStream(), uploadPath.resolve(filename),
                    StandardCopyOption.REPLACE_EXISTING);
            photoPath = filename;
        }

        Report report = new Report();
        report.setDescription(description);
        report.setLatitude(latitude);
        report.setLongitude(longitude);
        report.setPhotoPath(photoPath);
        report.setUser(user);
        return ResponseEntity.ok(reportRepository.save(report));
    }

    // Helper: get User entity from the JWT's embedded username
    private User getUser(UserDetails userDetails) {
        return userRepository.findByUsername(userDetails.getUsername())
            .orElseThrow(() -> new RuntimeException("User not found"));
    }
}
