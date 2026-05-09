package com.smartwaste.repository;

import com.smartwaste.model.PickupSchedule;
import com.smartwaste.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PickupScheduleRepository extends JpaRepository<PickupSchedule, String> {

    // existing
    List<PickupSchedule> findByUserOrderByPickupDateAsc(User user);

    // NEW: admin — get all pickups from all users
    List<PickupSchedule> findAllByOrderByPickupDateDesc();

    // NEW: filter by status
    List<PickupSchedule> findByStatusOrderByPickupDateDesc(String status);
}

