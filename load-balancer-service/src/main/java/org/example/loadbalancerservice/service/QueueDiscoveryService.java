package org.example.loadbalancerservice.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.loadbalancerservice.model.QueueInfo;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;

@Service
public class QueueDiscoveryService {

    @Value("${rabbitmq.management.url}")
    private String managementUrl;

    @Value("${rabbitmq.management.username}")
    private String username;

    @Value("${rabbitmq.management.password}")
    private String password;

    private final ObjectMapper objectMapper = new ObjectMapper();

    public List<QueueInfo> discoverQueues() {
        try {
            String url = managementUrl.replaceAll("/+$", "")
                    + "/api/queues/%2F";

            String response = RestClient.builder()
                    .build()
                    .get()
                    .uri(URI.create(url))
                    .headers(headers ->
                            headers.setBasicAuth(username, password))
                    .retrieve()
                    .body(String.class);

            JsonNode queues = objectMapper.readTree(response);

            List<QueueInfo> result = new ArrayList<>();

            for (JsonNode queue : queues) {
                String name = queue.path("name").asText();
                int consumers = queue.path("consumers").asInt();

                if (name.startsWith("ingest.queue.") && consumers > 0) {
                    long messagesReady =
                            queue.path("messages_ready").asLong();

                    long messagesUnacknowledged =
                            queue.path("messages_unacknowledged").asLong();

                    result.add(new QueueInfo(
                            name,
                            messagesReady,
                            messagesUnacknowledged
                    ));
                }
            }

            result.sort((a, b) -> a.name().compareTo(b.name()));

            if (result.isEmpty()) {
                throw new IllegalStateException(
                        "No monitoring ingest queues were found"
                );
            }

            return result;

        } catch (Exception e) {
            throw new IllegalStateException(
                    "Could not discover monitoring queues from RabbitMQ: "
                            + e.getMessage(),
                    e
            );
        }
    }
}
