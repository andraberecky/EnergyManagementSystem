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

    public DeviceController(DeviceService deviceService){
        this.deviceService = deviceService;
    }

    @GetMapping
    public List<DeviceModel> getAllDevices(){
        return deviceService.getAllDevices();
    }

    @GetMapping("/{id}")
    public DeviceModel getDeviceById(@PathVariable Long id){
        return deviceService.getDeviceById(id);
    }

    @PostMapping
    public DeviceModel createDevice(@Valid @RequestBody DeviceModel device){
        return deviceService.createDevice(device);
    }

    @PutMapping("/{id}")
    public DeviceModel updateDevice(@PathVariable Long id, @Valid @RequestBody DeviceModel device){
        return deviceService.updateDevice(id, device);
    }
    @DeleteMapping("/{id}")
    public void deleteDevice(@PathVariable Long id) {
        deviceService.deleteDevice(id);
    }

    @PutMapping("/{deviceId}/assign/{userId}")
    public DeviceModel assignDevice(
            @PathVariable Long deviceId,
            @PathVariable Long userId) {
        return deviceService.assignDevice(deviceId, userId);
    }

    @GetMapping("/user/{userId}")
    public List<DeviceModel> getDevicesByUser(
            @PathVariable Long userId) {
        return deviceService.getDevicesByUser(userId);
    }

    @PutMapping("/{deviceId}/unassign")
    public DeviceModel unassignDevice(@PathVariable Long deviceId) {
        return deviceService.unassignDevice(deviceId);
    }

    @PostMapping("/internal/users/{userId}")
    public void addUserRef(@PathVariable Long userId) {
        deviceService.addUserRef(userId);
    }

    @DeleteMapping("/internal/users/{userId}")
    public void removeUserRef(@PathVariable Long userId) {
        deviceService.removeUserRef(userId);
    }
}

