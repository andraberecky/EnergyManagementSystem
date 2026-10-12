package org.example.device;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
@Service
public class DeviceService {

    private final DeviceRepository deviceRepository;

    public DeviceService(DeviceRepository deviceRepository) {
        this.deviceRepository = deviceRepository;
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
        DeviceModel device = getDeviceById(deviceId);
        device.setUserId(userId);
        return deviceRepository.save(device);
    }

    public List<DeviceModel> getDevicesByUser(Long userId) {
        return deviceRepository.findByUserId(userId);
    }

}
