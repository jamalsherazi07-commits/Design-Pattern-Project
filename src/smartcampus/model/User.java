package smartcampus.model;

import smartcampus.notification.NotificationChannel;

/**
 * Represents a campus member (Student or Staff) participating in course registration,
 * room booking, and personalized multi-channel notifications.
 */
public class User {
    private final String userId;
    private final String name;
    private final String email;
    private final String phoneNumber;
    private final UserRole role;
    private NotificationChannel preferredChannel;

    public User(String userId, String name, String email, String phoneNumber,
                UserRole role, NotificationChannel preferredChannel) {
        if (userId == null || userId.isBlank()) {
            throw new IllegalArgumentException("userId must not be blank");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("name must not be blank");
        }
        if (role == null) {
            throw new IllegalArgumentException("role must not be null");
        }
        this.userId = userId;
        this.name = name;
        this.email = email == null ? "" : email;
        this.phoneNumber = phoneNumber == null ? "" : phoneNumber;
        this.role = role;
        this.preferredChannel = preferredChannel == null ? NotificationChannel.APP_ALERT : preferredChannel;
    }

    public String getUserId() {
        return userId;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public UserRole getRole() {
        return role;
    }

    public NotificationChannel getPreferredChannel() {
        return preferredChannel;
    }

    public void setPreferredChannel(NotificationChannel preferredChannel) {
        if (preferredChannel == null) {
            throw new IllegalArgumentException("preferredChannel must not be null");
        }
        this.preferredChannel = preferredChannel;
    }

    @Override
    public String toString() {
        return String.format("%s (%s, %s)", name, userId, role);
    }
}
