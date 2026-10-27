package org.example.device.repository;

import org.example.device.model.DeviceModel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DeviceRepository
        extends JpaRepository<DeviceModel, Long> {

    List<DeviceModel> findByUsername(String username);
}
