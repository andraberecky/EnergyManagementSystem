package org.example.loadbalancerservice.listener;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.rabbitmq.client.Channel;
import org.example.loadbalancerservice.config.RabbitMQConfig;
import org.example.loadbalancerservice.model.QueueInfo;
import org.example.loadbalancerservice.service.LoadBalancerService;
import org.example.loadbalancerservice.service.QueueDiscoveryService;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Component
public class DeviceDataListener {

    private final QueueDiscoveryService queueDiscoveryService;
    private final LoadBalancerService loadBalancerService;
    private final RabbitTemplate rabbitTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public DeviceDataListener(
            QueueDiscoveryService queueDiscoveryService,
            LoadBalancerService loadBalancerService,
            RabbitTemplate rabbitTemplate) {

        this.queueDiscoveryService = queueDiscoveryService;
        this.loadBalancerService = loadBalancerService;
        this.rabbitTemplate = rabbitTemplate;
    }

    @RabbitListener(queues = RabbitMQConfig.DEVICE_DATA_QUEUE)
    public void receiveMessage(Message message, Channel channel) {

        long deliveryTag = message.getMessageProperties()
                .getDeliveryTag();

        try {
            String jsonMessage = new String(
                    message.getBody(),
                    StandardCharsets.UTF_8
            );

            JsonNode json = objectMapper.readTree(jsonMessage);

            JsonNode deviceIdNode = json.get("device_id");

            if (deviceIdNode == null || !deviceIdNode.canConvertToLong()) {
                throw new IllegalArgumentException(
                        "Invalid device_id in received message"
                );
            }

            Long deviceId = deviceIdNode.asLong();

            if (deviceId <= 0) {
                throw new IllegalArgumentException(
                        "Device ID must be positive"
                );
            }

            List<QueueInfo> queues =
                    queueDiscoveryService.discoverQueues();

            String destinationQueue =
                    loadBalancerService.selectQueue(deviceId, queues);

            CorrelationData correlationData =
                    new CorrelationData(UUID.randomUUID().toString());

            System.out.println(
                    "Device " + deviceId +
                            " routed to " + destinationQueue
            );

            rabbitTemplate.send(
                    "",
                    destinationQueue,
                    message,
                    correlationData
            );

            CorrelationData.Confirm confirm =
                    correlationData.getFuture().get(
                            10,
                            TimeUnit.SECONDS
                    );

            if (!confirm.ack()) {
                throw new IllegalStateException(
                        "RabbitMQ did not confirm message publication: "
                                + confirm.reason()
                );
            }

            if (correlationData.getReturned() != null) {
                throw new IllegalStateException(
                        "Message could not be routed to "
                                + destinationQueue
                );
            }

            channel.basicAck(deliveryTag, false);

            System.out.println(
                    "Message successfully forwarded to "
                            + destinationQueue
            );

        } catch (Exception e) {

            System.err.println(
                    "Error forwarding device measurement: "
                            + e.getMessage()
            );

            try {
                channel.basicNack(deliveryTag, false, true);
            } catch (Exception nackException) {
                throw new IllegalStateException(
                        "Could not reject original RabbitMQ message",
                        nackException
                );
            }
        }
    }
}
