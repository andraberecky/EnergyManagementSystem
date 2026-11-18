package org.example.monitoring.messaging;

public class SynchronizationEvent {

    private String eventType;
    private String username;
    private Long deviceId;
    private String name;
    private double maximumConsumption;
    private String location;

    public SynchronizationEvent() {
    }

    public String getEventType() {
        return eventType;
    }

    public String getUsername() {
        return username;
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

    public void setEventType(String eventType) {
        this.eventType = eventType;
    }

    public void setUsername(String username) {
        this.username = username;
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
}