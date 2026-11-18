package org.example.devicedatasimulator.model;

import java.time.LocalDateTime;

public class DeviceMeasurement {

    private LocalDateTime timestamp;
    private Long device_id;
    private double measurement_value;

    public DeviceMeasurement() {
    }

    public DeviceMeasurement(LocalDateTime timestamp, Long device_id, double measurement_value) {
        this.timestamp = timestamp;
        this.device_id = device_id;
        this.measurement_value = measurement_value;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public Long getDevice_id() {
        return device_id;
    }

    public void setDevice_id(Long device_id) {
        this.device_id = device_id;
    }

    public double getMeasurement_value() {
        return measurement_value;
    }

    public void setMeasurement_value(double measurement_value) {
        this.measurement_value = measurement_value;
    }
}
