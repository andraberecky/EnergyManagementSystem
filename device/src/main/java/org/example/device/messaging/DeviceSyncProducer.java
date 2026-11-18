package org.example.device.messaging;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.device.model.DeviceModel;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
public class DeviceSyncProducer {

    private final RabbitTemplate rabbitTemplate;
    private final ObjectMapper objectMapper;

    public DeviceSyncProducer(
            RabbitTemplate rabbitTemplate,
            ObjectMapper objectMapper) {
        this.rabbitTemplate = rabbitTemplate;
        this.objectMapper = objectMapper;
    }

    public void publishDeviceCreated(DeviceModel device) {
        publishDeviceEvent("DEVICE_CREATED", device, "device.created");
    }

    public void publishDeviceUpdated(DeviceModel device) {
        publishDeviceEvent("DEVICE_UPDATED", device, "device.updated");
    }

    public void publishDeviceDeleted(Long deviceId) {
        SynchronizationEvent event = new SynchronizationEvent(
                "DEVICE_DELETED",
                null,
                deviceId,
                null,
                0.0,
                null
        );

        publish(event, "device.deleted");
    }

    private void publishDeviceEvent(
            String eventType,
            DeviceModel device,
            String routingKey) {

        SynchronizationEvent event = new SynchronizationEvent(
                eventType,
                device.getUsername(),
                device.getId(),
                device.getName(),
                device.getMaximumConsumption(),
                device.getLocation()
        );

        publish(event, routingKey);
    }

    private void publish(
            SynchronizationEvent event,
            String routingKey) {
        try {
            String message = objectMapper.writeValueAsString(event);

            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.SYNCHRONIZATION_EXCHANGE,
                    routingKey,
                    message
            );

        } catch (JsonProcessingException e) {
            throw new IllegalStateException(
                    "Could not serialize device synchronization event", e);
        }
    }
}
