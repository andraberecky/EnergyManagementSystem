package org.example.customersupport.consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.customersupport.config.RabbitMQConfig;
import org.example.customersupport.model.OverconsumptionNotification;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

@Component
public class NotificationConsumer {

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final SimpMessagingTemplate messagingTemplate;

    public NotificationConsumer(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    @RabbitListener(queues = RabbitMQConfig.NOTIFICATION_QUEUE)
    public void receiveNotification(String message) {
        try {
            OverconsumptionNotification notification =
                    objectMapper.readValue(
                            message,
                            OverconsumptionNotification.class
                    );

            messagingTemplate.convertAndSendToUser(
                    notification.getUsername(),
                    "/queue/notifications",
                    notification
            );

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
