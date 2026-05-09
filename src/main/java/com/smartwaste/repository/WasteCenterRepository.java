package com.smartwaste.repository;

import com.smartwaste.model.WasteCenter;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface WasteCenterRepository extends JpaRepository<WasteCenter, String> {

    // existing
    List<WasteCenter> findByActiveTrue();
    List<WasteCenter> findByType(String type);
    boolean existsByName(String name);

    // JpaRepository already provides save(), delete(), findAll()
    // No extra methods needed for admin CRUD
}
