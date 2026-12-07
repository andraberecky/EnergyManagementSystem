package org.example.loadbalancerservice.service;

import org.example.loadbalancerservice.model.QueueInfo;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Comparator;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class LoadBalancerService {

    public enum Strategy {
        RENDEZVOUS_HASHING,
        LEAST_BACKLOG
    }

    @Value("${load-balancer.strategy:RENDEZVOUS_HASHING}")
    private Strategy strategy;
    private static final Logger log =
            LoggerFactory.getLogger(LoadBalancerService.class);

    public String selectQueue(Long deviceId, List<QueueInfo> queues) {
        if (queues == null || queues.isEmpty()) {
            throw new IllegalStateException(
                    "No monitoring ingest queues are available"
            );
        }

        return switch (strategy) {
            case RENDEZVOUS_HASHING -> selectByRendezvousHashing(
                    deviceId, queues
            );
            case LEAST_BACKLOG -> selectByLeastBacklog(deviceId, queues);
        };
    }


    private String selectByLeastBacklog(Long deviceId, List<QueueInfo> queues) {
        long minBacklog = queues.stream()
                .mapToLong(QueueInfo::backlog)
                .min()
                .orElseThrow();

        log.info("LEAST_BACKLOG - Device {}", deviceId);

        queues.forEach(queue -> log.info(
                "{} -> ready: {}, unacknowledged: {}, total backlog: {}",
                queue.name(),
                queue.messagesReady(),
                queue.messagesUnacknowledged(),
                queue.backlog()
        ));

        String selectedQueue = queues.stream()
                .filter(queue -> queue.backlog() == minBacklog)
                .max(Comparator.comparing(
                        queue -> calculateHash(deviceId, queue.name())
                ))
                .orElseThrow()
                .name();

        log.info("Selected queue: {} with backlog {}",
                selectedQueue, minBacklog);

        return selectedQueue;
    }


    private String selectByRendezvousHashing(
            Long deviceId,
            List<QueueInfo> queues
    ) {
        return queues.stream()
                .max(Comparator.comparing(
                        queue -> calculateHash(deviceId, queue.name())
                ))
                .orElseThrow()
                .name();
    }

    private BigInteger calculateHash(Long deviceId, String queueName) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            String value = deviceId + ":" + queueName;

            byte[] hash = digest.digest(
                    value.getBytes(StandardCharsets.UTF_8)
            );

            return new BigInteger(1, hash);

        } catch (Exception e) {
            throw new IllegalStateException("Could not calculate hash", e);
        }
    }
}
