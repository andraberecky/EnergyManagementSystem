package org.example.device.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.device.service.DeviceService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class DeviceSyncConsumer {

    private final DeviceService deviceService;
    private final ObjectMapper objectMapper;

    public DeviceSyncConsumer(
            DeviceService deviceService,
            ObjectMapper objectMapper) {
        this.deviceService = deviceService;
        this.objectMapper = objectMapper;
    }


    @RabbitListener(queues = RabbitMQConfig.DEVICE_SYNC_QUEUE)
    public void receiveUserEvent(String message) {
        try {
            SynchronizationEvent event =
                    objectMapper.readValue(message, SynchronizationEvent.class);

            if (event.getEventType() == null) {
                throw new IllegalArgumentException("Event type is missing");
            }

            switch (event.getEventType()) {
                case "USER_CREATED":
                    validateUsername(event.getUsername());
                    deviceService.addUserRef(event.getUsername());
                    System.out.println(
                            "User reference created from RabbitMQ: "
                                    + event.getUsername()
                    );
                    break;

                case "USER_DELETED":
                    validateUsername(event.getUsername());
                    deviceService.removeUserRef(event.getUsername());
                    System.out.println(
                            "User reference removed from RabbitMQ: "
                                    + event.getUsername()
                    );
                    break;

                default:
                    System.out.println(
                            "Ignored synchronization event: "
                                    + event.getEventType()
                    );
            }

        } catch (Exception e) {
            throw new IllegalStateException(
                    "Could not process user synchronization event", e);
        }
    }

    private void validateUsername(String username) {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Username is missing");
        }
    }

}
