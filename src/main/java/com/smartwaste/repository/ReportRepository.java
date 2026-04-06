package com.smartwaste.repository;

import com.smartwaste.model.Report;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ReportRepository extends JpaRepository<Report, String> {
    // Spring auto-generates SQL from method name: SELECT * FROM reports WHERE user_id = ?
    List<Report> findByUserIdOrderByCreatedAtDesc(String userId);
    List<Report> findAllByOrderByCreatedAtDesc();
}
