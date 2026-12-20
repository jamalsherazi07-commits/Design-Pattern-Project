package smartcampus.observer;

import smartcampus.model.User;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Immutable event payload published by campus subsystems (Course Registration, Room Booking)
 * and consumed by Observer subscribers (Notification Service, Analytics Dashboard).
 */
public final class CampusEvent {
    private final EventType type;
    private final User actor;
    private final String targetId;
    private final String message;
    private final boolean urgent;
    private final LocalDateTime timestamp;
    private final Map<String, Object> metadata;

    public CampusEvent(EventType type, User actor, String targetId, String message,
                       boolean urgent, Map<String, Object> metadata) {
        if (type == null) {
            throw new IllegalArgumentException("EventType must not be null");
        }
        this.type = type;
        this.actor = actor;
        this.targetId = targetId;
        this.message = message;
        this.urgent = urgent;
        this.timestamp = LocalDateTime.now();
        this.metadata = metadata == null
                ? Collections.emptyMap()
                : Collections.unmodifiableMap(new LinkedHashMap<>(metadata));
    }

    public EventType getType() {
        return type;
    }

    public User getActor() {
        return actor;
    }

    public String getTargetId() {
        return targetId;
    }

    public String getMessage() {
        return message;
    }

    public boolean isUrgent() {
        return urgent;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public Map<String, Object> getMetadata() {
        return metadata;
    }

    public Object getMeta(String key) {
        return metadata.get(key);
    }

    @Override
    public String toString() {
        return String.format("[%s] %s - %s", type, targetId, message);
    }
}
