package smartcampus.notification;

import smartcampus.model.User;
import smartcampus.observer.CampusEvent;
import smartcampus.observer.CampusEventListener;
import smartcampus.observer.EventType;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Module 2: Notification Service.
 * Plays two GoF roles simultaneously:
 * 1) Observer (implements CampusEventListener) reacting to registration and room booking events.
 * 2) Strategy Context selecting Email, SMS, or App Alert delivery strategies at runtime.
 */
public class NotificationService implements CampusEventListener {
    private final Map<NotificationChannel, NotificationStrategy> strategies = new EnumMap<>(NotificationChannel.class);
    private final List<NotificationMessage> sentLog = new ArrayList<>();
    private NotificationStrategy overrideStrategy;
    private boolean consoleOutputEnabled = true;

    public NotificationService() {
        registerStrategy(new EmailNotificationStrategy());
        registerStrategy(new SMSNotificationStrategy());
        registerStrategy(new AppAlertNotificationStrategy());
    }

    public void registerStrategy(NotificationStrategy strategy) {
        if (strategy != null) {
            strategies.put(strategy.getChannel(), strategy);
        }
    }

    /**
     * Allows runtime swapping of a global override strategy (e.g., emergency SMS broadcast mode).
     * Pass null to revert to each user's preferred channel strategy.
     */
    public void setOverrideStrategy(NotificationStrategy overrideStrategy) {
        this.overrideStrategy = overrideStrategy;
    }

    public void setConsoleOutputEnabled(boolean enabled) {
        this.consoleOutputEnabled = enabled;
    }

    @Override
    public void onCampusEvent(CampusEvent event) {
        if (event == null || event.getActor() == null) {
            return;
        }
        User recipient = event.getActor();
        String subject = buildSubject(event.getType(), event.getTargetId());
        dispatch(recipient, subject, event.getMessage(), event.isUrgent());

        // Urgent events (such as room booking cancellations) also trigger an instant App Alert if primary isn't App Alert
        if (event.isUrgent() && overrideStrategy == null
                && recipient.getPreferredChannel() != NotificationChannel.APP_ALERT) {
            NotificationStrategy alertFallback = strategies.get(NotificationChannel.APP_ALERT);
            if (alertFallback != null) {
                NotificationMessage alert = alertFallback.send(recipient, subject, event.getMessage(), true);
                recordMessage(alert);
            }
        }
    }

    public NotificationMessage dispatch(User recipient, String subject, String body, boolean urgent) {
        NotificationStrategy activeStrategy = overrideStrategy != null
                ? overrideStrategy
                : strategies.get(recipient.getPreferredChannel());
        if (activeStrategy == null) {
            activeStrategy = strategies.get(NotificationChannel.APP_ALERT);
        }
        NotificationMessage message = activeStrategy.send(recipient, subject, body, urgent);
        recordMessage(message);
        return message;
    }

    private void recordMessage(NotificationMessage message) {
        sentLog.add(message);
        if (consoleOutputEnabled) {
            System.out.println("  >> NOTIFY " + message);
        }
    }

    private String buildSubject(EventType type, String targetId) {
        switch (type) {
            case COURSE_REGISTERED:
                return "Enrollment Confirmed: " + targetId;
            case COURSE_DROPPED:
                return "Course Dropped: " + targetId;
            case GRADE_RECORDED:
                return "Grade Posted: " + targetId;
            case ROOM_BOOKED:
                return "Room Reservation Confirmed: " + targetId;
            case BOOKING_CANCELLED:
                return "Room Reservation Cancelled: " + targetId;
            default:
                return "Campus Update: " + targetId;
        }
    }

    public List<NotificationMessage> getSentLog() {
        return Collections.unmodifiableList(sentLog);
    }

    public List<NotificationMessage> getNotificationsForUser(String userId) {
        List<NotificationMessage> result = new ArrayList<>();
        for (NotificationMessage msg : sentLog) {
            if (msg.getRecipientId().equals(userId)) {
                result.add(msg);
            }
        }
        return Collections.unmodifiableList(result);
    }
}
