package org.example.device.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;


@Entity
@Table(name="devices")
public class DeviceModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false)
    private String name;

    @NotNull
    @DecimalMin(value="0.0", inclusive = false)
    @Column(nullable = false)
    private double maximumConsumption;

    private String location;
    private Long userId;

    public DeviceModel() {

    }
    public DeviceModel(Long id, String name, double maximumConsumption, String location, Long userId) {
        this.id = id;
        this.name = name;
        this.maximumConsumption = maximumConsumption;
        this.location = location;
        this.userId = userId;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public @NotBlank String getName() {
        return name;
    }

    public void setName(@NotBlank String name) {
        this.name = name;
    }

    @NotNull
    @DecimalMin(value = "0.0", inclusive = false)
    public double getMaximumConsumption() {
        return maximumConsumption;
    }

    public void setMaximumConsumption(@NotNull @DecimalMin(value = "0.0", inclusive = false) double maximumConsumption) {
        this.maximumConsumption = maximumConsumption;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

}
