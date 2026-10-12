package org.example.device;

import org.springframework.data.jpa.repository.JpaRepository;
import org.example.device.DeviceModel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DeviceRepository
        extends JpaRepository<DeviceModel, Long> {

    List<DeviceModel> findByUserId(Long userId);
}