package org.example.monitoring.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "device_measurements",
        uniqueConstraints = {
                @UniqueConstraint(
                        columnNames = {"device_id", "measurement_timestamp"}
                )
        }
)
public class DeviceMeasurementEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "device_id", nullable = false)
    private Long deviceId;

    @Column(name = "measurement_timestamp", nullable = false)
    private LocalDateTime timestamp;

    @Column(name = "measurement_value", nullable = false)
    private double measurementValue;

    public DeviceMeasurementEntity() {
    }

    public DeviceMeasurementEntity(
            Long deviceId,
            LocalDateTime timestamp,
            double measurementValue) {
        this.deviceId = deviceId;
        this.timestamp = timestamp;
        this.measurementValue = measurementValue;
    }

    public Long getId() {
        return id;
    }

    public Long getDeviceId() {
        return deviceId;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public double getMeasurementValue() {
        return measurementValue;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setDeviceId(Long deviceId) {
        this.deviceId = deviceId;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public void setMeasurementValue(double measurementValue) {
        this.measurementValue = measurementValue;
    }
}
