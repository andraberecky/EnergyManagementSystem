package org.example.device.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.example.device.model.DeviceModel;
import org.example.device.service.DeviceService;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import java.util.List;

@RestController
@RequestMapping("/devices")
@Tag(name = "Device Management", description = "Operations for managing energy devices")
@SecurityRequirement(name = "Bearer Authentication")
public class DeviceController {

    private final DeviceService deviceService;

    public DeviceController(DeviceService deviceService) {
        this.deviceService = deviceService;
    }

    @Operation(
            summary = "Get all devices",
            description = "Returns the list of all registered devices."
    )
    @ApiResponse(responseCode = "200", description = "Devices retrieved successfully")
    @GetMapping
    public List<DeviceModel> getAllDevices() {
        return deviceService.getAllDevices();
    }

    @Operation(
            summary = "Get device by ID",
            description = "Returns a device identified by its ID."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Device found"),
            @ApiResponse(responseCode = "404", description = "Device not found")
    })
    @GetMapping("/{id}")
    public DeviceModel getDeviceById(
            @Parameter(description = "ID of the device", example = "1")
            @PathVariable Long id) {
        return deviceService.getDeviceById(id);
    }

    @Operation(
            summary = "Create a device",
            description = "Registers a new energy device."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Device created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid device data")
    })
    @PostMapping
    public DeviceModel createDevice(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Device information",
                    required = true
            )
            @Valid @RequestBody DeviceModel device) {
        return deviceService.createDevice(device);
    }

    @Operation(
            summary = "Update a device",
            description = "Updates the information of an existing device."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Device updated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid device data"),
            @ApiResponse(responseCode = "404", description = "Device not found")
    })
    @PutMapping("/{id}")
    public DeviceModel updateDevice(
            @Parameter(description = "ID of the device to update", example = "1")
            @PathVariable Long id,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Updated device information",
                    required = true
            )
            @Valid @RequestBody DeviceModel device) {
        return deviceService.updateDevice(id, device);
    }

    @Operation(
            summary = "Delete a device",
            description = "Deletes a device identified by its ID."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Device deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Device not found")
    })
    @DeleteMapping("/{id}")
    public void deleteDevice(
            @Parameter(description = "ID of the device to delete", example = "1")
            @PathVariable Long id) {
        deviceService.deleteDevice(id);
    }

    @Operation(
            summary = "Assign device to user",
            description = "Associates an existing device with a user."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Device assigned successfully"),
            @ApiResponse(responseCode = "404", description = "Device or user not found")
    })
    @PutMapping("/{deviceId}/assign/{username}")
    public DeviceModel assignDevice(
            @Parameter(description = "ID of the device", example = "1")
            @PathVariable Long deviceId,
            @Parameter(description = "Username of the user", example = "client1")
            @PathVariable String username) {
        return deviceService.assignDevice(deviceId, username);
    }

    @Operation(
            summary = "Get devices by user",
            description = "Returns all devices assigned to a specific user."
    )
    @ApiResponse(responseCode = "200", description = "User devices retrieved successfully")
    @GetMapping("/user/{username}")
    public List<DeviceModel> getDevicesByUser(
            @Parameter(description = "Username of the user", example = "client1")
            @PathVariable String username) {
        return deviceService.getDevicesByUser(username);
    }

    @Operation(
            summary = "Unassign device",
            description = "Removes the user assignment from a device."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Device unassigned successfully"),
            @ApiResponse(responseCode = "404", description = "Device not found")
    })
    @PutMapping("/{deviceId}/unassign")
    public DeviceModel unassignDevice(
            @Parameter(description = "ID of the device", example = "1")
            @PathVariable Long deviceId) {
        return deviceService.unassignDevice(deviceId);
    }

//    @Operation(
//            summary = "Add user reference",
//            description = "Registers a user reference internally in the Device Service."
//    )
//    @ApiResponse(responseCode = "200", description = "User reference added successfully")
//    @PostMapping("/internal/users/{username}")
//    public void addUserRef(
//            @Parameter(description = "Username to register", example = "client1")
//            @PathVariable String username) {
//        deviceService.addUserRef(username);
//    }
//
//    @Operation(
//            summary = "Remove user reference",
//            description = "Removes a user reference internally from the Device Service."
//    )
//    @ApiResponse(responseCode = "200", description = "User reference removed successfully")
//    @DeleteMapping("/internal/users/{username}")
//    public void removeUserRef(
//            @Parameter(description = "Username to remove", example = "client1")
//            @PathVariable String username) {
//        deviceService.removeUserRef(username);
//    }
}
