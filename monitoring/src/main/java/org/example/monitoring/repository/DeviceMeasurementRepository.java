package org.example.monitoring.repository;

import org.example.monitoring.entity.DeviceMeasurementEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DeviceMeasurementRepository extends JpaRepository<DeviceMeasurementEntity, Long> {
}
