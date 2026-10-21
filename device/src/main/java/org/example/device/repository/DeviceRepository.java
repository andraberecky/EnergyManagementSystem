package org.example.device.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.example.device.model.DeviceModel;

import java.util.List;

public interface DeviceRepository
        extends JpaRepository<DeviceModel, Long> {

    List<DeviceModel> findByUserId(Long userId);
}