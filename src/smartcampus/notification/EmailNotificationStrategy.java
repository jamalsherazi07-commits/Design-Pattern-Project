package smartcampus.notification;

import smartcampus.model.User;

/**
 * GoF Strategy Pattern: ConcreteStrategy for Email notifications.
 */
public class EmailNotificationStrategy implements NotificationStrategy {

    @Override
    public NotificationChannel getChannel() {
        return NotificationChannel.EMAIL;
    }

    @Override
    public NotificationMessage send(User recipient, String subject, String body, boolean urgent) {
        String address = recipient.getEmail().isBlank()
                ? recipient.getUserId().toLowerCase() + "@case.edu.pk"
                : recipient.getEmail();
        String formattedSubject = urgent ? "[URGENT] " + subject : subject;
        return new NotificationMessage(
                recipient.getUserId(),
                recipient.getName(),
                address,
                NotificationChannel.EMAIL,
                formattedSubject,
                body,
                urgent
        );
    }
}
