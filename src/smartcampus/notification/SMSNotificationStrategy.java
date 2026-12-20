package smartcampus.notification;

import smartcampus.model.User;

/**
 * GoF Strategy Pattern: ConcreteStrategy for SMS notifications.
 */
public class SMSNotificationStrategy implements NotificationStrategy {

    @Override
    public NotificationChannel getChannel() {
        return NotificationChannel.SMS;
    }

    @Override
    public NotificationMessage send(User recipient, String subject, String body, boolean urgent) {
        String phone = recipient.getPhoneNumber().isBlank() ? "+92-300-0000000" : recipient.getPhoneNumber();
        String compactBody = body.length() > 140 ? body.substring(0, 137) + "..." : body;
        return new NotificationMessage(
                recipient.getUserId(),
                recipient.getName(),
                phone,
                NotificationChannel.SMS,
                subject,
                compactBody,
                urgent
        );
    }
}
