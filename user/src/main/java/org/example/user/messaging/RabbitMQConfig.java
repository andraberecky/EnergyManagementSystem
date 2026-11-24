package org.example.user.messaging;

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

    public static final String USER_REGISTRATION_QUEUE =
            "user-registration-queue";

    @Bean
    public TopicExchange synchronizationExchange() {
        return new TopicExchange(
                SYNCHRONIZATION_EXCHANGE,
                true,
                false
        );
    }

    @Bean
    public Queue userRegistrationQueue() {
        return new Queue(USER_REGISTRATION_QUEUE, true);
    }

    @Bean
    public Binding userRegistrationBinding(
            Queue userRegistrationQueue,
            TopicExchange synchronizationExchange) {

        return BindingBuilder
                .bind(userRegistrationQueue)
                .to(synchronizationExchange)
                .with("user.created");
    }

    @Bean
    public ObjectMapper objectMapper() {
        return new ObjectMapper();
    }
}
