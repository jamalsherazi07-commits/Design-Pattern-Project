package smartcampus.notification;

import smartcampus.model.User;

/**
 * GoF Strategy Pattern: Strategy interface for Notification delivery.
 * Encapsulates interchangeable delivery algorithms (Email, SMS, App Alert).
 */
public interface NotificationStrategy {
    NotificationChannel getChannel();

    NotificationMessage send(User recipient, String subject, String body, boolean urgent);
}
