package org.example.monitoring.repository;

import org.example.monitoring.entity.MonitoredDeviceEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MonitoredDeviceRepository
        extends JpaRepository<MonitoredDeviceEntity, Long> {
}