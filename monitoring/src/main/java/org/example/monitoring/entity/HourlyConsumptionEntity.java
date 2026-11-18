package org.example.monitoring.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "hourly_consumption",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = {"device_id", "hour_start"})
        }
)
public class HourlyConsumptionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "device_id", nullable = false)
    private Long deviceId;

    @Column(name = "hour_start", nullable = false)
    private LocalDateTime hourStart;

    @Column(name = "total_consumption", nullable = false)
    private double totalConsumption;

    public HourlyConsumptionEntity() {
    }

    public HourlyConsumptionEntity(Long deviceId, LocalDateTime hourStart, double totalConsumption) {
        this.deviceId = deviceId;
        this.hourStart = hourStart;
        this.totalConsumption = totalConsumption;
    }

    public Long getId() {
        return id;
    }

    public Long getDeviceId() {
        return deviceId;
    }

    public LocalDateTime getHourStart() {
        return hourStart;
    }

    public double getTotalConsumption() {
        return totalConsumption;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setDeviceId(Long deviceId) {
        this.deviceId = deviceId;
    }

    public void setHourStart(LocalDateTime hourStart) {
        this.hourStart = hourStart;
    }

    public void setTotalConsumption(double totalConsumption) {
        this.totalConsumption = totalConsumption;
    }
}
