package com.smartwaste.repository;

import com.smartwaste.model.Report;
import com.smartwaste.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ReportRepository extends JpaRepository<Report, String> {

    // existing
    List<Report> findByUserOrderByCreatedAtDesc(User user);

    // NEW: admin — get all reports from all users
    List<Report> findAllByOrderByCreatedAtDesc();

    // NEW: filter by status
    List<Report> findByStatusOrderByCreatedAtDesc(String status);
}

