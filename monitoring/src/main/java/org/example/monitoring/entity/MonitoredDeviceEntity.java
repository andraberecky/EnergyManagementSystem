package org.example.monitoring.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "monitored_devices")
public class MonitoredDeviceEntity {

    @Id
    @Column(name = "device_id")
    private Long deviceId;

    @Column(nullable = false)
    private String name;

    @Column(name = "maximum_consumption", nullable = false)
    private double maximumConsumption;

    private String location;

    @Column(name = "username")
    private String username;

    public MonitoredDeviceEntity() {
    }

    public MonitoredDeviceEntity(
            Long deviceId,
            String name,
            double maximumConsumption,
            String location,
            String username) {
        this.deviceId = deviceId;
        this.name = name;
        this.maximumConsumption = maximumConsumption;
        this.location = location;
        this.username = username;
    }

    public Long getDeviceId() {
        return deviceId;
    }

    public String getName() {
        return name;
    }

    public double getMaximumConsumption() {
        return maximumConsumption;
    }

    public String getLocation() {
        return location;
    }

    public String getUsername() {
        return username;
    }

    public void setDeviceId(Long deviceId) {
        this.deviceId = deviceId;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setMaximumConsumption(double maximumConsumption) {
        this.maximumConsumption = maximumConsumption;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public void setUsername(String username) {
        this.username = username;
    }
}