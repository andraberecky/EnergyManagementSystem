package org.example.user.messaging;

public class UserSyncEvent {

    private String eventType;
    private String username;

    public UserSyncEvent() {
    }

    public UserSyncEvent(String eventType, String username) {
        this.eventType = eventType;
        this.username = username;
    }

    public String getEventType() {
        return eventType;
    }

    public void setEventType(String eventType) {
        this.eventType = eventType;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }
}