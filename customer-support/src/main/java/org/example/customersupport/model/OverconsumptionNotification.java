package org.example.customersupport.model;

public class OverconsumptionNotification {

    private Long deviceId;
    private String username;
    private String deviceName;
    private double measuredConsumption;
    private double maximumConsumption;
    private String message;

    public OverconsumptionNotification() {
    }

    public Long getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(Long deviceId) {
        this.deviceId = deviceId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getDeviceName() {
        return deviceName;
    }

    public void setDeviceName(String deviceName) {
        this.deviceName = deviceName;
    }

    public double getMeasuredConsumption() {
        return measuredConsumption;
    }

    public void setMeasuredConsumption(double measuredConsumption) {
        this.measuredConsumption = measuredConsumption;
    }

    public double getMaximumConsumption() {
        return maximumConsumption;
    }

    public void setMaximumConsumption(double maximumConsumption) {
        this.maximumConsumption = maximumConsumption;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
