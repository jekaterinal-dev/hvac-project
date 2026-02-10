package com.example.hvac.repository;

import com.example.hvac.model.OptimizationLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface OptimizationLogRepository extends JpaRepository<OptimizationLog, Long> {
    // Fetches the last 20 records (approx. 5 hours of data) for the UI dashboard
    List<OptimizationLog> findTop15ByOrderByTimestampDesc();
    // Retrieves the most recent decision to ensure continuity after system restart
    OptimizationLog findTopByOrderByTimestampDesc();
    // Collects all data from a specific point to calculate daily savings
    List<OptimizationLog> findAllByTimestampAfter(LocalDateTime dateTime);
}


