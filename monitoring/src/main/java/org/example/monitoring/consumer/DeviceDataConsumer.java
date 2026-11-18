package org.example.monitoring.consumer;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.monitoring.config.RabbitMQConfig;
import org.example.monitoring.entity.DeviceMeasurementEntity;
import org.example.monitoring.entity.HourlyConsumptionEntity;
import org.example.monitoring.repository.DeviceMeasurementRepository;
import org.example.monitoring.repository.HourlyConsumptionRepository;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class DeviceDataConsumer {

    private final DeviceMeasurementRepository repository;
    private final HourlyConsumptionRepository hourlyRepository;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public DeviceDataConsumer(
            DeviceMeasurementRepository repository,
            HourlyConsumptionRepository hourlyRepository) {
        this.repository = repository;
        this.hourlyRepository = hourlyRepository;
    }

    @RabbitListener(queues = RabbitMQConfig.DEVICE_DATA_QUEUE)
    public void receiveMessage(String message) {
        try {
            System.out.println("Received message from RabbitMQ: " + message);

            JsonNode json = objectMapper.readTree(message);

            JsonNode timestampNode = json.get("timestamp");
            LocalDateTime timestamp;

            if (timestampNode.isArray()) {
                timestamp = LocalDateTime.of(
                        timestampNode.get(0).asInt(),
                        timestampNode.get(1).asInt(),
                        timestampNode.get(2).asInt(),
                        timestampNode.get(3).asInt(),
                        timestampNode.get(4).asInt(),
                        timestampNode.get(5).asInt(),
                        timestampNode.get(6).asInt()
                );
            } else {
                timestamp = LocalDateTime.parse(timestampNode.asText());
            }

            Long deviceId = json.get("device_id").asLong();
            double measurementValue = json.get("measurement_value").asDouble();

            DeviceMeasurementEntity measurement = new DeviceMeasurementEntity(
                    deviceId,
                    timestamp,
                    measurementValue
            );

            repository.save(measurement);

            LocalDateTime hourStart = timestamp
                    .withMinute(0)
                    .withSecond(0)
                    .withNano(0);

            HourlyConsumptionEntity hourlyConsumption =
                    hourlyRepository.findByDeviceIdAndHourStart(deviceId, hourStart)
                            .orElse(new HourlyConsumptionEntity(
                                    deviceId,
                                    hourStart,
                                    0.0
                            ));

            hourlyConsumption.setTotalConsumption(
                    hourlyConsumption.getTotalConsumption() + measurementValue
            );

            hourlyRepository.save(hourlyConsumption);

            System.out.println("Measurement saved: Device " + deviceId
                    + " - " + measurementValue + " kWh");

            System.out.println("Hourly consumption updated: Device " + deviceId
                    + " - " + hourlyConsumption.getTotalConsumption() + " kWh");

        } catch (Exception e) {
            System.err.println("Error processing measurement: " + e.getMessage());
        }
    }
}
