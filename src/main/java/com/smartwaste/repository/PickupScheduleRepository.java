package com.smartwaste.repository;

import com.smartwaste.model.PickupSchedule;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PickupScheduleRepository extends JpaRepository<PickupSchedule, String> {
    List<PickupSchedule> findByUserIdOrderByCreatedAtDesc(String userId);
}
