package org.example.monitoring.dto;

public class HourlyConsumptionDTO {

    private String hour;
    private double consumption;

    public HourlyConsumptionDTO(String hour, double consumption) {
        this.hour = hour;
        this.consumption = consumption;
    }

    public String getHour() {
        return hour;
    }

    public double getConsumption() {
        return consumption;
    }
}
