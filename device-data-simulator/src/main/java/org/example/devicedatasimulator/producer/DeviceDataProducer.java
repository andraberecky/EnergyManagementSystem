package org.example.devicedatasimulator.producer;

import org.example.devicedatasimulator.config.RabbitMQConfig;
import org.example.devicedatasimulator.model.DeviceMeasurement;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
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

    private static final Long[] ALL_DEVICE_IDS = {
            1L, 2L, 3L,
            13L, 14L, 15L,
            16L, 17L, 18L,
            19L, 20L, 21L,
            22L, 23L, 24L,
            25L
    };

    private final Long[] deviceIds;
    private final Map<Long, Double> baseLoads = new LinkedHashMap<>();

    public DeviceDataProducer(
            RabbitTemplate rabbitTemplate,
            @Value("${DEVICE_SLOT:1}") int deviceSlot,
            @Value("${DEVICE_COUNT:3}") int deviceCount) {

        this.rabbitTemplate = rabbitTemplate;

        int startIndex = (deviceSlot - 1) * deviceCount;

        if (deviceSlot < 1 || deviceCount < 1 || startIndex >= ALL_DEVICE_IDS.length) {
            throw new IllegalArgumentException("Invalid simulator slot or device count");
        }

        int endIndex = Math.min(startIndex + deviceCount, ALL_DEVICE_IDS.length);

        deviceIds = new Long[endIndex - startIndex];

        for (int i = startIndex; i < endIndex; i++) {
            Long deviceId = ALL_DEVICE_IDS[i];
            deviceIds[i - startIndex] = deviceId;
            baseLoads.put(deviceId, 0.8 + random.nextDouble() * 0.7);
        }

        System.out.println(
                "Simulator slot " + deviceSlot +
                        " initialized with devices " +
                        java.util.Arrays.toString(deviceIds)
        );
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
