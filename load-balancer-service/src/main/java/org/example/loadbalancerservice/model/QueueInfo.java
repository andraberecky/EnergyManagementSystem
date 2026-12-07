package org.example.loadbalancerservice.model;

public record QueueInfo(
        String name,
        long messagesReady,
        long messagesUnacknowledged
) {
    public long backlog() {
        return messagesReady + messagesUnacknowledged;
    }
}
