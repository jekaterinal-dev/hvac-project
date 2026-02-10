package com.example.hvac.repository;

import com.example.hvac.model.PriceEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface NordPoolRepository extends JpaRepository<PriceEntity, Long> {

    Optional<PriceEntity> findByTimestamp(LocalDateTime timestamp);
    List<PriceEntity> findAllByTimestampBetween(LocalDateTime start, LocalDateTime end);
}
