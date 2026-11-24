package org.example.monitoring.repository;

import org.example.monitoring.entity.DeviceMeasurementEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;

public interface DeviceMeasurementRepository
        extends JpaRepository<DeviceMeasurementEntity, Long> {

    boolean existsByDeviceIdAndTimestamp(
            Long deviceId,
            LocalDateTime timestamp
    );
}
