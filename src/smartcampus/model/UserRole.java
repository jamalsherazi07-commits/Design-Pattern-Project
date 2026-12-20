package smartcampus.model;

/**
 * Defines user roles within the Smart Campus Management System.
 * Used by Room Booking Factory Method creators for role-based authorization
 * and by Notification / Analytics subsystems for audience segmentation.
 */
public enum UserRole {
    STUDENT,
    STAFF
}
