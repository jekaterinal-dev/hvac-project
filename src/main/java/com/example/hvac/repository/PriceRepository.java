package com.example.hvac.repository;

import com.example.hvac.model.PriceEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface PriceRepository extends JpaRepository<PriceEntity, Long> {

    Optional<PriceEntity> findByTimestamp(LocalDateTime timestamp);
    boolean existsByTimestamp(LocalDateTime timestamp);
    List<PriceEntity> findAllByOrderByTimestampAsc();
    Optional<PriceEntity> findFirstByTimestampBeforeOrderByTimestampDesc(LocalDateTime timestamp);
}