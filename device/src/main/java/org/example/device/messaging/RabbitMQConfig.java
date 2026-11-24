package org.example.device.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String SYNCHRONIZATION_EXCHANGE =
            "synchronization-exchange";

    public static final String DEVICE_SYNC_QUEUE =
            "device-sync-queue";

    @Bean
    public TopicExchange synchronizationExchange() {
        return new TopicExchange(
                SYNCHRONIZATION_EXCHANGE,
                true,
                false
        );
    }

    @Bean
    public Queue deviceSyncQueue() {
        return new Queue(DEVICE_SYNC_QUEUE, true);
    }

    @Bean
    public Binding deviceUserCreatedBinding(
            Queue deviceSyncQueue,
            TopicExchange synchronizationExchange) {
        return BindingBuilder
                .bind(deviceSyncQueue)
                .to(synchronizationExchange)
                .with("user.created");
    }

    @Bean
    public Binding deviceUserDeletedBinding(
            Queue deviceSyncQueue,
            TopicExchange synchronizationExchange) {
        return BindingBuilder
                .bind(deviceSyncQueue)
                .to(synchronizationExchange)
                .with("user.deleted");
    }

    @Bean
    public ObjectMapper objectMapper() {
        return new ObjectMapper();
    }
}
