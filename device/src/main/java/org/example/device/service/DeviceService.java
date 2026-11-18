package org.example.device.service;

import jakarta.transaction.Transactional;
import org.example.device.messaging.DeviceSyncProducer;
import org.example.device.model.DeviceModel;
import org.example.device.model.UserRef;
import org.example.device.repository.DeviceRepository;
import org.example.device.repository.UserRefRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class DeviceService {

    private final DeviceRepository deviceRepository;
    private final UserRefRepository userRefRepository;
    private final DeviceSyncProducer deviceSyncProducer;

    public DeviceService(
            DeviceRepository deviceRepository,
            UserRefRepository userRefRepository,
            DeviceSyncProducer deviceSyncProducer) {
        this.deviceRepository = deviceRepository;
        this.userRefRepository = userRefRepository;
        this.deviceSyncProducer = deviceSyncProducer;
    }

    public List<DeviceModel> getAllDevices() {
        return deviceRepository.findAll();
    }

    public DeviceModel getDeviceById(Long id) {
        return deviceRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Device not found"));
    }

    public DeviceModel createDevice(DeviceModel device) {
        device.setId(null);
        device.setUsername(null);

        DeviceModel saved = deviceRepository.save(device);

        deviceSyncProducer.publishDeviceCreated(saved);

        return saved;
    }

    public DeviceModel updateDevice(
            Long id, DeviceModel updatedDevice) {

        DeviceModel device = getDeviceById(id);

        device.setName(updatedDevice.getName());
        device.setMaximumConsumption(updatedDevice.getMaximumConsumption());
        device.setLocation(updatedDevice.getLocation());

        DeviceModel saved = deviceRepository.save(device);

        deviceSyncProducer.publishDeviceUpdated(saved);

        return saved;
    }

    public void deleteDevice(Long id) {
        DeviceModel device = getDeviceById(id);

        deviceRepository.delete(device);

        deviceSyncProducer.publishDeviceDeleted(id);
    }

    public DeviceModel assignDevice(Long deviceId, String username) {
        if (!userRefRepository.existsById(username)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "User not found");
        }

        DeviceModel device = getDeviceById(deviceId);
        device.setUsername(username);

        DeviceModel saved = deviceRepository.save(device);

        deviceSyncProducer.publishDeviceUpdated(saved);

        return saved;
    }

    public DeviceModel unassignDevice(Long deviceId) {
        DeviceModel device = getDeviceById(deviceId);
        device.setUsername(null);

        DeviceModel saved = deviceRepository.save(device);

        deviceSyncProducer.publishDeviceUpdated(saved);

        return saved;
    }

    public void addUserRef(String username) {
        if (!userRefRepository.existsById(username)) {
            userRefRepository.save(new UserRef(username));
        }
    }

    @Transactional
    public void removeUserRef(String username) {
        deviceRepository.findByUsername(username).forEach(device -> {
            device.setUsername(null);

            DeviceModel saved = deviceRepository.save(device);

            deviceSyncProducer.publishDeviceUpdated(saved);
        });

        userRefRepository.deleteById(username);
    }

    public List<DeviceModel> getDevicesByUser(String username) {
        if (!userRefRepository.existsById(username)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "User not found");
        }

        return deviceRepository.findByUsername(username);
    }
}
