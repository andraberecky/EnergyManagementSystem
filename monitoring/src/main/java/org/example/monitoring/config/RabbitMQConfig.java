package org.example.monitoring.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.SimpleMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import com.fasterxml.jackson.databind.ObjectMapper;

@Configuration
public class RabbitMQConfig {

    public static final String DEVICE_DATA_QUEUE =
            "device-data-queue";

    public static final String SYNCHRONIZATION_EXCHANGE =
            "synchronization-exchange";

    public static final String MONITORING_SYNC_QUEUE =
            "monitoring-sync-queue";

    public static final String NOTIFICATION_QUEUE =
            "notification-queue";

    @Bean
    public Queue deviceDataQueue() {
        return new Queue(DEVICE_DATA_QUEUE, true);
    }

    @Bean
    public TopicExchange synchronizationExchange() {
        return new TopicExchange(
                SYNCHRONIZATION_EXCHANGE,
                true,
                false
        );
    }

    @Bean
    public Queue monitoringSyncQueue() {
        return new Queue(MONITORING_SYNC_QUEUE, true);
    }

    @Bean
    public Binding monitoringSyncBinding(
            @Qualifier("monitoringSyncQueue") Queue monitoringSyncQueue,
            TopicExchange synchronizationExchange) {

        return BindingBuilder
                .bind(monitoringSyncQueue)
                .to(synchronizationExchange)
                .with("device.*");
    }

    @Bean
    public MessageConverter messageConverter() {
        return new SimpleMessageConverter();
    }

    @Bean
    public ObjectMapper objectMapper() {
        return new ObjectMapper();
    }

    @Bean
    public Queue notificationQueue() {
        return new Queue(NOTIFICATION_QUEUE, true);
    }

    @Bean
    public Queue monitoringIngestQueue(
            @Value("${replica.id}") String replicaId) {

        return new Queue("ingest.queue." + replicaId, true);
    }

}