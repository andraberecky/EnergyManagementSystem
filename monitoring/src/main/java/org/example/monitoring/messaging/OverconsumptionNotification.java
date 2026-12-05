package org.example.monitoring.messaging;

public class OverconsumptionNotification {

    private Long deviceId;
    private String username;
    private String deviceName;
    private double measuredConsumption;
    private double maximumConsumption;
    private String message;

    public OverconsumptionNotification() {
    }

    public OverconsumptionNotification(
            Long deviceId,
            String username,
            String deviceName,
            double measuredConsumption,
            double maximumConsumption,
            String message) {
        this.deviceId = deviceId;
        this.username = username;
        this.deviceName = deviceName;
        this.measuredConsumption = measuredConsumption;
        this.maximumConsumption = maximumConsumption;
        this.message = message;
    }

    public Long getDeviceId() {
        return deviceId;
    }

    public String getUsername() {
        return username;
    }

    public String getDeviceName() {
        return deviceName;
    }

    public double getMeasuredConsumption() {
        return measuredConsumption;
    }

    public double getMaximumConsumption() {
        return maximumConsumption;
    }

    public String getMessage() {
        return message;
    }

    public void setDeviceId(Long deviceId) {
        this.deviceId = deviceId;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public void setDeviceName(String deviceName) {
        this.deviceName = deviceName;
    }

    public void setMeasuredConsumption(double measuredConsumption) {
        this.measuredConsumption = measuredConsumption;
    }

    public void setMaximumConsumption(double maximumConsumption) {
        this.maximumConsumption = maximumConsumption;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}