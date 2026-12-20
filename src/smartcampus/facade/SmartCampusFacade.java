package smartcampus.facade;

import smartcampus.analytics.AnalyticsDashboard;
import smartcampus.analytics.AnalyticsReport;
import smartcampus.analytics.AnalyticsReportStrategy;
import smartcampus.booking.RoomBooking;
import smartcampus.booking.RoomBookingService;
import smartcampus.model.Course;
import smartcampus.model.Room;
import smartcampus.model.TimeSlot;
import smartcampus.model.User;
import smartcampus.notification.NotificationChannel;
import smartcampus.notification.NotificationMessage;
import smartcampus.notification.NotificationService;
import smartcampus.notification.NotificationStrategy;
import smartcampus.observer.CampusEventPublisher;
import smartcampus.registration.CourseRegistrationService;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * GoF Facade Pattern: Unified entry point for the Smart Campus Management System.
 * Wires and coordinates all four subsystems (Course Registration, Room Booking,
 * Notification System, Analytics Dashboard) and connects Observer subscribers
 * to the CampusEventPublisher automatically.
 */
public class SmartCampusFacade {
    private final CampusEventPublisher eventPublisher;
    private final CourseRegistrationService registrationService;
    private final RoomBookingService roomBookingService;
    private final NotificationService notificationService;
    private final AnalyticsDashboard analyticsDashboard;
    private final Map<String, User> users = new LinkedHashMap<>();

    public SmartCampusFacade() {
        this.eventPublisher = new CampusEventPublisher();
        this.registrationService = new CourseRegistrationService(eventPublisher);
        this.roomBookingService = new RoomBookingService(eventPublisher);
        this.notificationService = new NotificationService();
        this.analyticsDashboard = new AnalyticsDashboard();

        // Cohesive Observer integration: both NotificationService and AnalyticsDashboard
        // automatically observe every event emitted by Registration and Room Booking.
        this.eventPublisher.subscribe(notificationService);
        this.eventPublisher.subscribe(analyticsDashboard);
    }

    // --- Setup & Catalog Management ---

    public void registerUser(User user) {
        if (user == null) {
            throw new IllegalArgumentException("User must not be null");
        }
        users.put(user.getUserId(), user);
    }

    public User getUser(String userId) {
        User user = users.get(userId);
        if (user == null) {
            throw new IllegalArgumentException("Unknown user ID: " + userId);
        }
        return user;
    }

    public Collection<User> getAllUsers() {
        return Collections.unmodifiableCollection(users.values());
    }

    public void addCourse(Course course) {
        registrationService.addCourse(course);
        analyticsDashboard.registerCourseMetadata(course);
    }

    public void addRoom(Room room) {
        roomBookingService.addRoom(room);
        analyticsDashboard.registerRoomMetadata(room);
    }

    // --- Module 1: Course Registration Operations ---

    public void registerForCourse(String studentId, String courseCode) {
        User student = getUser(studentId);
        registrationService.registerStudent(student, courseCode);
    }

    public void dropCourse(String studentId, String courseCode) {
        User student = getUser(studentId);
        registrationService.dropStudent(student, courseCode);
    }

    public List<Course> viewStudentSchedule(String studentId) {
        getUser(studentId);
        return registrationService.getStudentSchedule(studentId);
    }

    public void recordStudentGrade(String staffId, String studentId, String courseCode, double gpaPoints) {
        User staff = getUser(staffId);
        User student = getUser(studentId);
        registrationService.recordGrade(staff, student, courseCode, gpaPoints);
    }

    // --- Module 3: Room Booking Operations (delegating to Factory Method creators) ---

    public RoomBooking bookRoom(String userId, String roomId, TimeSlot slot, String purpose, int attendees) {
        User requester = getUser(userId);
        return roomBookingService.bookRoom(requester, roomId, slot, purpose, attendees);
    }

    public void cancelRoomBooking(String bookingId, String userId) {
        User actor = getUser(userId);
        roomBookingService.cancelBooking(bookingId, actor);
    }

    public List<RoomBooking> getActiveRoomBookings() {
        return roomBookingService.getActiveBookings();
    }

    // --- Module 2: Notification System Controls ---

    public void updatePreferredNotificationChannel(String userId, NotificationChannel channel) {
        User user = getUser(userId);
        user.setPreferredChannel(channel);
    }

    public void setGlobalNotificationOverride(NotificationStrategy strategy) {
        notificationService.setOverrideStrategy(strategy);
    }

    public List<NotificationMessage> getNotificationsForUser(String userId) {
        return notificationService.getNotificationsForUser(userId);
    }

    public List<NotificationMessage> getAllSentNotifications() {
        return notificationService.getSentLog();
    }

    // --- Module 4: Analytics Dashboard Controls ---

    public AnalyticsReport viewAnalytics(AnalyticsReportStrategy strategy) {
        return analyticsDashboard.generateReport(strategy);
    }

    // --- Accessors for subsystem inspection ---

    public CampusEventPublisher getEventPublisher() {
        return eventPublisher;
    }

    public CourseRegistrationService getRegistrationService() {
        return registrationService;
    }

    public RoomBookingService getRoomBookingService() {
        return roomBookingService;
    }

    public NotificationService getNotificationService() {
        return notificationService;
    }

    public AnalyticsDashboard getAnalyticsDashboard() {
        return analyticsDashboard;
    }
}
