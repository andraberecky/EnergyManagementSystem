package org.example.user.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String SYNCHRONIZATION_EXCHANGE =
            "synchronization-exchange";

    @Bean
    public TopicExchange synchronizationExchange() {
        return new TopicExchange(
                SYNCHRONIZATION_EXCHANGE,
                true,
                false
        );
    }

    @Bean
    public ObjectMapper objectMapper() {
        return new ObjectMapper();
    }
}
