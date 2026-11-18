package org.example.device.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.device.service.DeviceService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class UserSyncConsumer {

    private final DeviceService deviceService;
    private final ObjectMapper objectMapper;

    public UserSyncConsumer(
            DeviceService deviceService,
            ObjectMapper objectMapper) {
        this.deviceService = deviceService;
        this.objectMapper = objectMapper;
    }

    @RabbitListener(queues = RabbitMQConfig.DEVICE_SYNC_QUEUE)
    public void receiveSynchronizationEvent(String message) {
        try {
            SynchronizationEvent event = objectMapper.readValue(
                    message,
                    SynchronizationEvent.class
            );

            if ("USER_CREATED".equals(event.getEventType())) {
                deviceService.addUserRef(event.getUsername());

            } else if ("USER_DELETED".equals(event.getEventType())) {
                deviceService.removeUserRef(event.getUsername());
            }

            System.out.println(
                    "Synchronization event processed: " + event.getEventType()
            );

        } catch (Exception e) {
            throw new IllegalStateException(
                    "Could not process synchronization event", e);
        }
    }
}
