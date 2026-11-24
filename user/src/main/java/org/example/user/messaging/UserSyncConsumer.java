package org.example.user.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.user.service.UserService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class UserSyncConsumer {

    private final UserService userService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public UserSyncConsumer(UserService userService) {
        this.userService = userService;
    }

    @RabbitListener(queues = RabbitMQConfig.USER_REGISTRATION_QUEUE)
    public void receiveUserEvent(String message) {
        try {
            UserSyncEvent event =
                    objectMapper.readValue(message, UserSyncEvent.class);

            if ("USER_CREATED".equals(event.getEventType())) {

                userService.createProfileFromEvent(event.getUsername(), event.getName(), event.getEmail(), event.getCity(), event.getRole());

                System.out.println(
                        "User profile created from RabbitMQ: "
                                + event.getUsername()
                );
            }

        } catch (Exception e) {
            throw new RuntimeException(
                    "Could not process user synchronization event", e);
        }
    }
}
