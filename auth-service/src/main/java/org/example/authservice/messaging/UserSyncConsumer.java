package org.example.authservice.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.authservice.service.AuthService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class UserSyncConsumer {

    private final AuthService authService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public UserSyncConsumer(AuthService authService) {
        this.authService = authService;
    }

    @RabbitListener(queues = RabbitMQConfig.AUTH_USER_SYNC_QUEUE)
    public void receiveUserEvent(String message) {
        try {
            UserSyncEvent event =
                    objectMapper.readValue(message, UserSyncEvent.class);

            if ("USER_DELETED".equals(event.getEventType())) {
                authService.deleteByUsername(event.getUsername());

                System.out.println(
                        "User deleted from Auth Service: " + event.getUsername()
                );

            } else if ("USER_UPDATED".equals(event.getEventType())) {
                authService.updateRole(
                        event.getUsername(),
                        event.getRole()
                );

                System.out.println(
                        "User updated in Auth Service: " + event.getUsername()
                );
            }

        } catch (Exception e) {
            throw new RuntimeException(
                    "Could not process user synchronization event", e);
        }
    }
}
