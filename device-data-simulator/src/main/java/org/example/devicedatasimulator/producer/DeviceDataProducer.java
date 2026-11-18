package org.example.devicedatasimulator.producer;

import org.example.devicedatasimulator.config.RabbitMQConfig;
import org.example.devicedatasimulator.model.DeviceMeasurement;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Random;

@Component
public class DeviceDataProducer {

    private final RabbitTemplate rabbitTemplate;
    private final Random random = new Random();

    private final Long[] deviceIds = {1L, 2L, 3L};

    private final double[] baseLoads = {0.8, 1.2, 1.5};

    public DeviceDataProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    @Scheduled(fixedRate = 600000)
    public void generateMeasurements() {

        LocalDateTime timestamp = LocalDateTime.now();

        for (int i = 0; i < deviceIds.length; i++) {

            double consumption = generateConsumption(timestamp.toLocalTime(), baseLoads[i]);

            DeviceMeasurement measurement = new DeviceMeasurement(
                    timestamp,
                    deviceIds[i],
                    Math.round(consumption * 100.0) / 100.0
            );

            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.DEVICE_DATA_QUEUE,
                    measurement
            );

            System.out.println("Sent measurement: " + measurement.getDevice_id()
                    + " - " + measurement.getMeasurement_value() + " kWh");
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
