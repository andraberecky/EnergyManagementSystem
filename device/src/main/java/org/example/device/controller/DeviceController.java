package org.example.device.controller;

import jakarta.validation.Valid;
import org.example.device.model.DeviceModel;
import org.example.device.service.DeviceService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/devices")
public class DeviceController {

    private final DeviceService deviceService;

    public DeviceController(DeviceService deviceService) {
        this.deviceService = deviceService;
    }

    @GetMapping
    public List<DeviceModel> getAllDevices() {
        return deviceService.getAllDevices();
    }

    @GetMapping("/{id}")
    public DeviceModel getDeviceById(@PathVariable Long id) {
        return deviceService.getDeviceById(id);
    }

    @PostMapping
    public DeviceModel createDevice(
            @Valid @RequestBody DeviceModel device) {
        return deviceService.createDevice(device);
    }

    @PutMapping("/{id}")
    public DeviceModel updateDevice(
            @PathVariable Long id,
            @Valid @RequestBody DeviceModel device) {
        return deviceService.updateDevice(id, device);
    }

    @DeleteMapping("/{id}")
    public void deleteDevice(@PathVariable Long id) {
        deviceService.deleteDevice(id);
    }

    @PutMapping("/{deviceId}/assign/{username}")
    public DeviceModel assignDevice(
            @PathVariable Long deviceId,
            @PathVariable String username) {
        return deviceService.assignDevice(deviceId, username);
    }

    @GetMapping("/user/{username}")
    public List<DeviceModel> getDevicesByUser(
            @PathVariable String username) {
        return deviceService.getDevicesByUser(username);
    }

    @PutMapping("/{deviceId}/unassign")
    public DeviceModel unassignDevice(
            @PathVariable Long deviceId) {
        return deviceService.unassignDevice(deviceId);
    }

    @PostMapping("/internal/users/{username}")
    public void addUserRef(@PathVariable String username) {
        deviceService.addUserRef(username);
    }

    @DeleteMapping("/internal/users/{username}")
    public void removeUserRef(@PathVariable String username) {
        deviceService.removeUserRef(username);
    }
}
