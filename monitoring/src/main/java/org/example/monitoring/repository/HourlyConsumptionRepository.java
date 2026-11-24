package org.example.monitoring.repository;

import org.example.monitoring.entity.HourlyConsumptionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface HourlyConsumptionRepository extends JpaRepository<HourlyConsumptionEntity, Long> {

    Optional<HourlyConsumptionEntity> findByDeviceIdAndHourStart(
            Long deviceId,
            LocalDateTime hourStart
    );

    List<HourlyConsumptionEntity> findByDeviceIdAndHourStartGreaterThanEqualAndHourStartLessThanOrderByHourStartAsc(
            Long deviceId,
            LocalDateTime start,
            LocalDateTime end
    );
}
