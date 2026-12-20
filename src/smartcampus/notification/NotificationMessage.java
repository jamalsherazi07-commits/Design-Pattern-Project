package smartcampus.notification;

import java.time.LocalDateTime;

/**
 * Immutable record of a dispatched notification for auditability and testing.
 */
public final class NotificationMessage {
    private final String recipientId;
    private final String recipientName;
    private final String destination;
    private final NotificationChannel channel;
    private final String subject;
    private final String body;
    private final boolean urgent;
    private final LocalDateTime sentAt;

    public NotificationMessage(String recipientId, String recipientName, String destination,
                               NotificationChannel channel, String subject, String body, boolean urgent) {
        this.recipientId = recipientId;
        this.recipientName = recipientName;
        this.destination = destination;
        this.channel = channel;
        this.subject = subject;
        this.body = body;
        this.urgent = urgent;
        this.sentAt = LocalDateTime.now();
    }

    public String getRecipientId() {
        return recipientId;
    }

    public String getRecipientName() {
        return recipientName;
    }

    public String getDestination() {
        return destination;
    }

    public NotificationChannel getChannel() {
        return channel;
    }

    public String getSubject() {
        return subject;
    }

    public String getBody() {
        return body;
    }

    public boolean isUrgent() {
        return urgent;
    }

    public LocalDateTime getSentAt() {
        return sentAt;
    }

    @Override
    public String toString() {
        return String.format("[%s%s -> %s (%s)] %s: %s",
                channel, urgent ? " URGENT" : "", recipientName, destination, subject, body);
    }
}
