package org.example.monitoring.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.monitoring.config.RabbitMQConfig;
import org.example.monitoring.entity.MonitoredDeviceEntity;
import org.example.monitoring.repository.MonitoredDeviceRepository;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class SynchronizationConsumer {

    private final MonitoredDeviceRepository repository;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public SynchronizationConsumer(
            MonitoredDeviceRepository repository) {
        this.repository = repository;
    }

    @RabbitListener(queues = RabbitMQConfig.MONITORING_SYNC_QUEUE)
    public void receiveSynchronizationEvent(String message) {
        try {
            SynchronizationEvent event = objectMapper.readValue(
                    message,
                    SynchronizationEvent.class
            );

            if ("DEVICE_CREATED".equals(event.getEventType())
                    || "DEVICE_UPDATED".equals(event.getEventType())) {

                MonitoredDeviceEntity device = new MonitoredDeviceEntity(
                        event.getDeviceId(),
                        event.getName(),
                        event.getMaximumConsumption(),
                        event.getLocation(),
                        event.getUsername()
                );

                repository.save(device);

                System.out.println(
                        "Device synchronized: " + event.getDeviceId()
                );

            } else if ("DEVICE_DELETED".equals(event.getEventType())) {

                repository.deleteById(event.getDeviceId());

                System.out.println(
                        "Device deleted from monitoring: " + event.getDeviceId()
                );
            }

        } catch (Exception e) {
            throw new IllegalStateException(
                    "Could not process synchronization event", e);
        }
    }
}
