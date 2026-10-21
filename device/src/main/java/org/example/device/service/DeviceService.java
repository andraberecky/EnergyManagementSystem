package org.example.device.service;

import jakarta.transaction.Transactional;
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

    public DeviceService(DeviceRepository deviceRepository, UserRefRepository userRefRepository) {
        this.deviceRepository = deviceRepository;
        this.userRefRepository = userRefRepository;
    }
    public List<DeviceModel> getAllDevices() {
        return deviceRepository.findAll();
    }

    public DeviceModel getDeviceById(Long id) {
        return deviceRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Device not found"));
    }

    public DeviceModel createDevice(DeviceModel device) {
        device.setId(null);
        device.setUserId(null);
        return deviceRepository.save(device);
    }

    public DeviceModel updateDevice(Long id, DeviceModel updatedDevice) {
        DeviceModel device = getDeviceById(id);

        device.setName(updatedDevice.getName());
        device.setMaximumConsumption(updatedDevice.getMaximumConsumption());
        device.setLocation(updatedDevice.getLocation());

        return deviceRepository.save(device);
    }

    public void deleteDevice(Long id) {
        DeviceModel device = getDeviceById(id);
        deviceRepository.delete(device);
    }

    public DeviceModel assignDevice(Long deviceId, Long userId) {
        if (!userRefRepository.existsById(userId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found");
        }
        DeviceModel device = getDeviceById(deviceId);
        device.setUserId(userId);
        return deviceRepository.save(device);
    }

    public DeviceModel unassignDevice(Long deviceId) {
        DeviceModel device = getDeviceById(deviceId);
        device.setUserId(null);
        return deviceRepository.save(device);
    }

    public void addUserRef(Long userId) {
        if (!userRefRepository.existsById(userId)) {
            userRefRepository.save(new UserRef(userId));
        }
    }

    @Transactional
    public void removeUserRef(Long userId) {
        deviceRepository.findByUserId(userId).forEach(d -> {
            d.setUserId(null);
            deviceRepository.save(d);
        });
        userRefRepository.deleteById(userId);
    }


    public List<DeviceModel> getDevicesByUser(Long userId) {
        if (!userRefRepository.existsById(userId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found");
        }
        return deviceRepository.findByUserId(userId);
    }
}
