package org.example.devicedatasimulator.producer;

import org.example.devicedatasimulator.config.RabbitMQConfig;
import org.example.devicedatasimulator.model.DeviceMeasurement;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Random;

@Component
public class DeviceDataProducer {

    private final RabbitTemplate rabbitTemplate;
    private final Random random = new Random();

    private final Long[] deviceIds = {1L, 2L, 3L};

    private final Map<Long, Double> baseLoads = new LinkedHashMap<>();

    public DeviceDataProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;

        for (Long deviceId : deviceIds) {
            baseLoads.put(deviceId, 0.8 + random.nextDouble() * 0.7);
        }
    }

    @Scheduled(fixedRate = 10000, initialDelay = 0)
    public void generateMeasurements() {

        LocalDateTime timestamp = LocalDateTime.now();

        for (Long deviceId : deviceIds) {

            double baseLoad = baseLoads.get(deviceId);

            double consumption = generateConsumption(
                    timestamp.toLocalTime(),
                    baseLoad
            );

            DeviceMeasurement measurement = new DeviceMeasurement(
                    timestamp,
                    deviceId,
                    Math.round(consumption * 100.0) / 100.0
            );

            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.DEVICE_DATA_QUEUE,
                    measurement
            );

            System.out.println(
                    "Sent measurement: Device " + deviceId
                            + " - " + measurement.getMeasurement_value()
                            + " kWh"
            );
        }
    }

    private double generateConsumption(LocalTime time, double baseLoad) {

        int hour = time.getHour();

        double multiplier;

        if (hour >= 0 && hour < 6) {
            multiplier = 0.4;
        } else if (hour >= 6 && hour < 17) {
            multiplier = 1.0;
        } else if (hour >= 17 && hour < 22) {
            multiplier = 1.5;
        } else {
            multiplier = 0.7;
        }

        double fluctuation = 0.8 + random.nextDouble() * 0.4;

        double averagePower = baseLoad * multiplier * fluctuation;

        return averagePower * (10.0 / 60.0);
    }
}