package org.example.user.messaging;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
public class UserSyncProducer {

    private final RabbitTemplate rabbitTemplate;
    private final ObjectMapper objectMapper;

    public UserSyncProducer(
            RabbitTemplate rabbitTemplate,
            ObjectMapper objectMapper) {
        this.rabbitTemplate = rabbitTemplate;
        this.objectMapper = objectMapper;
    }

    public void publishUserCreated(String username) {
        publish(new UserSyncEvent("USER_CREATED", username), "user.created");
    }

    public void publishUserDeleted(String username) {
        publish(new UserSyncEvent("USER_DELETED", username), "user.deleted");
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
            throw new IllegalStateException(
                    "Could not serialize user synchronization event", e);
        }
    }
}
