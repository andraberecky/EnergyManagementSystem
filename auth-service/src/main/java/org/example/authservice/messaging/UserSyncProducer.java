package org.example.authservice.messaging;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
public class UserSyncProducer {

    private final RabbitTemplate rabbitTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public UserSyncProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publishUserCreated(
            String username,
            String name,
            String email,
            String city,
            String role) {

        UserSyncEvent event = new UserSyncEvent(
                "USER_CREATED",
                username,
                name,
                email,
                city,
                role
        );

        publish(event, "user.created");
    }

    private void publish(UserSyncEvent event, String routingKey) {
        try {
            String message = objectMapper.writeValueAsString(event);

            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.SYNCHRONIZATION_EXCHANGE,
                    routingKey,
                    message
            );

        } catch (JsonProcessingException e) {
            throw new RuntimeException(
                    "Could not serialize user synchronization event", e);
        }
    }
}
