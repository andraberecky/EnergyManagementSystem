package org.example.authservice.messaging;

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

    public static final String AUTH_USER_SYNC_QUEUE =
            "auth-user-sync-queue";

    @Bean
    public TopicExchange synchronizationExchange() {
        return new TopicExchange(
                SYNCHRONIZATION_EXCHANGE,
                true,
                false
        );
    }

    @Bean
    public Queue authUserSyncQueue() {
        return new Queue(AUTH_USER_SYNC_QUEUE, true);
    }

    @Bean
    public Binding authUserDeletedBinding(
            Queue authUserSyncQueue,
            TopicExchange synchronizationExchange) {

        return BindingBuilder
                .bind(authUserSyncQueue)
                .to(synchronizationExchange)
                .with("user.deleted");
    }

    @Bean
    public Binding authUserUpdatedBinding(
            Queue authUserSyncQueue,
            TopicExchange synchronizationExchange) {

        return BindingBuilder
                .bind(authUserSyncQueue)
                .to(synchronizationExchange)
                .with("user.updated");
    }
}
