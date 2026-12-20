package smartcampus.notification;

import smartcampus.model.User;

/**
 * GoF Strategy Pattern: ConcreteStrategy for mobile/web App Alert push notifications.
 */
public class AppAlertNotificationStrategy implements NotificationStrategy {

    @Override
    public NotificationChannel getChannel() {
        return NotificationChannel.APP_ALERT;
    }

    @Override
    public NotificationMessage send(User recipient, String subject, String body, boolean urgent) {
        String deviceToken = "app-push://" + recipient.getUserId();
        return new NotificationMessage(
                recipient.getUserId(),
                recipient.getName(),
                deviceToken,
                NotificationChannel.APP_ALERT,
                subject,
                body,
                urgent
        );
    }
}
