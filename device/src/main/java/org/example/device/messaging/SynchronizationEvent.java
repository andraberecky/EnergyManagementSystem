package org.example.device.messaging;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class SynchronizationEvent {

    private String eventType;
    private String username;
    private Long deviceId;
    private String name;
    private double maximumConsumption;
    private String location;

    public SynchronizationEvent() {
    }

    public SynchronizationEvent(
            String eventType,
            String username,
            Long deviceId,
            String name,
            double maximumConsumption,
            String location) {
        this.eventType = eventType;
        this.username = username;
        this.deviceId = deviceId;
        this.name = name;
        this.maximumConsumption = maximumConsumption;
        this.location = location;
    }

    public String getEventType() {
        return eventType;
    }

    public void setEventType(String eventType) {
        this.eventType = eventType;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public Long getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(Long deviceId) {
        this.deviceId = deviceId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getMaximumConsumption() {
        return maximumConsumption;
    }

    public void setMaximumConsumption(double maximumConsumption) {
        this.maximumConsumption = maximumConsumption;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }
}
