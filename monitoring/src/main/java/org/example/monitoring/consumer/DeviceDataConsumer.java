package org.example.monitoring.consumer;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.monitoring.config.RabbitMQConfig;
import org.example.monitoring.entity.DeviceMeasurementEntity;
import org.example.monitoring.entity.HourlyConsumptionEntity;
import org.example.monitoring.entity.MonitoredDeviceEntity;
import org.example.monitoring.messaging.SynchronizationEvent;
import org.example.monitoring.repository.DeviceMeasurementRepository;
import org.example.monitoring.repository.HourlyConsumptionRepository;
import org.example.monitoring.repository.MonitoredDeviceRepository;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.example.monitoring.messaging.OverconsumptionNotification;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;

@Component
public class DeviceDataConsumer {

    private final DeviceMeasurementRepository repository;
    private final HourlyConsumptionRepository hourlyRepository;
    private final MonitoredDeviceRepository monitoredDeviceRepository;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final RabbitTemplate rabbitTemplate;
    @Value("${processing.delay-ms:0}")
    private long processingDelayMs;

    public DeviceDataConsumer(
            DeviceMeasurementRepository repository,
            HourlyConsumptionRepository hourlyRepository,
            MonitoredDeviceRepository monitoredDeviceRepository,
            RabbitTemplate rabbitTemplate) {
        this.repository = repository;
        this.hourlyRepository = hourlyRepository;
        this.monitoredDeviceRepository = monitoredDeviceRepository;
        this.rabbitTemplate = rabbitTemplate;
    }

    @Transactional
    @RabbitListener(queues = "#{monitoringIngestQueue.name}")
    public void receiveMessage(Message message) {
        try {
            String jsonMessage = new String(
                    message.getBody(),
                    StandardCharsets.UTF_8
            );

            System.out.println("Received message from RabbitMQ: " + jsonMessage);

            if (processingDelayMs > 0) {
                try {
                    Thread.sleep(processingDelayMs);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw new IllegalStateException("Message processing interrupted", e);
                }
            }

            JsonNode json = objectMapper.readTree(jsonMessage);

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

            if (deviceId <= 0 || measurementValue < 0
                    || !Double.isFinite(measurementValue)) {
                throw new IllegalArgumentException("Invalid measurement received");
            }

            if (repository.existsByDeviceIdAndTimestamp(deviceId, timestamp)) {
                System.out.println("Duplicate measurement ignored: Device "
                        + deviceId + " at " + timestamp);
                return;
            }

            DeviceMeasurementEntity measurement = new DeviceMeasurementEntity(
                    deviceId,
                    timestamp,
                    measurementValue
            );

            repository.save(measurement);

            MonitoredDeviceEntity device = monitoredDeviceRepository
                    .findById(deviceId)
                    .orElse(null);

            if (device != null) {
                System.out.println("Device found: " + device.getName());
                System.out.println("Assigned user: " + device.getUsername());
                System.out.println("Measurement value: " + measurementValue);
                System.out.println("Maximum consumption: " + device.getMaximumConsumption());

                if (measurementValue > device.getMaximumConsumption()) {

                    OverconsumptionNotification notification =
                            new OverconsumptionNotification(
                                    deviceId,
                                    device.getUsername(),
                                    device.getName(),
                                    measurementValue,
                                    device.getMaximumConsumption(),
                                    "Device exceeded maximum consumption!"
                            );

                    try {
                        String notificationJson =
                                objectMapper.writeValueAsString(notification);

                        System.out.println("Sending notification to queue: "
                                + RabbitMQConfig.NOTIFICATION_QUEUE);

                        rabbitTemplate.convertAndSend(
                                RabbitMQConfig.NOTIFICATION_QUEUE,
                                notificationJson
                        );

                        System.out.println(
                                "Overconsumption notification sent for device: " + deviceId
                        );

                    } catch (Exception e) {
                        throw new IllegalStateException(
                                "Could not send overconsumption notification", e
                        );
                    }
                }
            } else {
                System.out.println("Device not found in monitored_devices: " + deviceId);
            }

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
            throw new IllegalStateException(
                    "Error processing measurement", e
            );
        }
    }

    @Transactional
    @RabbitListener(queues = RabbitMQConfig.MONITORING_SYNC_QUEUE)
    public void receiveDeviceSynchronizationEvent(Message message) {
        try {
            String jsonMessage = new String(
                    message.getBody(),
                    StandardCharsets.UTF_8
            );

            SynchronizationEvent event = objectMapper.readValue(
                    jsonMessage,
                    SynchronizationEvent.class
            );

            if (event.getEventType() == null || event.getDeviceId() == null) {
                throw new IllegalArgumentException(
                        "Invalid device synchronization event"
                );
            }

            switch (event.getEventType()) {

                case "DEVICE_CREATED":
                case "DEVICE_UPDATED":

                    MonitoredDeviceEntity device = new MonitoredDeviceEntity(
                            event.getDeviceId(),
                            event.getName(),
                            event.getMaximumConsumption(),
                            event.getLocation(),
                            event.getUsername()
                    );

                    monitoredDeviceRepository.save(device);

                    System.out.println(
                            "Monitoring saved device: " + event.getDeviceId()
                                    + ", name: " + event.getName()
                    );
                    break;

                case "DEVICE_DELETED":

                    monitoredDeviceRepository.deleteById(event.getDeviceId());

                    System.out.println(
                            "Monitoring deleted device: " + event.getDeviceId()
                    );
                    break;

                default:
                    System.out.println(
                            "Unknown synchronization event: "
                                    + event.getEventType()
                    );
            }

        } catch (Exception e) {
            throw new IllegalStateException(
                    "Could not process device synchronization event", e
            );
        }
    }
}