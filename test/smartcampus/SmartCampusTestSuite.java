package smartcampus;

import smartcampus.analytics.AnalyticsReport;
import smartcampus.analytics.CoursePopularityStrategy;
import smartcampus.analytics.RoomUsageStrategy;
import smartcampus.analytics.StudentPerformanceStrategy;
import smartcampus.booking.ClassroomBooking;
import smartcampus.booking.LabBooking;
import smartcampus.booking.RoomBooking;
import smartcampus.booking.StudyRoomBooking;
import smartcampus.facade.SmartCampusFacade;
import smartcampus.model.Course;
import smartcampus.model.Room;
import smartcampus.model.RoomType;
import smartcampus.model.TimeSlot;
import smartcampus.model.User;
import smartcampus.model.UserRole;
import smartcampus.notification.AppAlertNotificationStrategy;
import smartcampus.notification.NotificationChannel;
import smartcampus.notification.NotificationMessage;
import smartcampus.notification.SMSNotificationStrategy;
import smartcampus.observer.CampusEvent;
import smartcampus.observer.CampusEventListener;
import smartcampus.observer.EventType;

import java.util.ArrayList;
import java.util.List;

/**
 * Automated verification test suite for all 4 Smart Campus modules and 4 GoF patterns.
 */
public class SmartCampusTestSuite {
    private static int passed = 0;
    private static int failed = 0;

    private static void assertTrue(boolean condition, String label) {
        if (condition) {
            passed++;
            System.out.println("[PASS] " + label);
        } else {
            failed++;
            System.err.println("[FAIL] " + label);
        }
    }

    private static void assertEquals(Object expected, Object actual, String label) {
        boolean eq = (expected == null && actual == null) || (expected != null && expected.equals(actual));
        if (eq) {
            passed++;
            System.out.println("[PASS] " + label);
        } else {
            failed++;
            System.err.println("[FAIL] " + label + " (expected=" + expected + ", actual=" + actual + ")");
        }
    }

    public static void main(String[] args) {
        testCourseRegistrationAndScheduleClashes();
        testRoomBookingFactoryMethodAndRoleEnforcement();
        testObserverDecouplingAndNotificationStrategies();
        testAnalyticsObserverAndStrategies();

        System.out.println("\n-----------------------------------------");
        System.out.printf("Test Summary: %d passed, %d failed%n", passed, failed);
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static SmartCampusFacade createFixtureFacade() {
        SmartCampusFacade campus = new SmartCampusFacade();
        campus.getNotificationService().setConsoleOutputEnabled(false);

        campus.registerUser(new User("STU-1", "Ayesha", "ayesha@case.edu.pk", "+92-300-1111111",
                UserRole.STUDENT, NotificationChannel.EMAIL));
        campus.registerUser(new User("STU-2", "Bilal", "bilal@case.edu.pk", "+92-300-2222222",
                UserRole.STUDENT, NotificationChannel.APP_ALERT));
        campus.registerUser(new User("STF-1", "Prof. Tariq", "tariq@case.edu.pk", "+92-300-3333333",
                UserRole.STAFF, NotificationChannel.SMS));

        campus.addRoom(new Room("CR-1", "Block A", 40, RoomType.CLASSROOM, "Projector"));
        campus.addRoom(new Room("LAB-1", "Block B", 25, RoomType.LAB, "25 Workstations"));
        campus.addRoom(new Room("SR-1", "Library", 6, RoomType.STUDY_ROOM, "Whiteboard"));

        campus.addCourse(new Course("SE-301", "Design Patterns", "STF-1", "Prof. Tariq",
                1, new TimeSlot("Mon", 9, 11), "CR-1"));
        campus.addCourse(new Course("CS-302", "Operating Systems", "STF-1", "Prof. Tariq",
                10, new TimeSlot("Mon", 10, 12), "CR-1"));
        campus.addCourse(new Course("DB-201", "Database Systems", "STF-1", "Prof. Tariq",
                10, new TimeSlot("Tue", 14, 16), "LAB-1"));

        return campus;
    }

    private static void testCourseRegistrationAndScheduleClashes() {
        SmartCampusFacade campus = createFixtureFacade();

        campus.registerForCourse("STU-1", "SE-301");
        campus.registerForCourse("STU-1", "DB-201");
        assertEquals(2, campus.viewStudentSchedule("STU-1").size(),
                "Student schedule contains two non-overlapping enrolled courses");

        // Capacity enforcement (SE-301 capacity = 1)
        boolean capacityBlocked = false;
        try {
            campus.registerForCourse("STU-2", "SE-301");
        } catch (IllegalStateException ex) {
            capacityBlocked = true;
        }
        assertTrue(capacityBlocked, "Capacity limit blocks second student from full course SE-301");

        // Schedule clash enforcement (CS-302 Mon 10-12 overlaps SE-301 Mon 9-11)
        boolean clashBlocked = false;
        try {
            campus.registerForCourse("STU-1", "CS-302");
        } catch (IllegalStateException ex) {
            clashBlocked = true;
        }
        assertTrue(clashBlocked, "TimeSlot overlap prevents registering clashing course CS-302");

        // Drop frees seat so STU-2 can now enroll
        campus.dropCourse("STU-1", "SE-301");
        campus.registerForCourse("STU-2", "SE-301");
        assertEquals(1, campus.viewStudentSchedule("STU-2").size(),
                "Dropping SE-301 frees seat for STU-2");
    }

    private static void testRoomBookingFactoryMethodAndRoleEnforcement() {
        SmartCampusFacade campus = createFixtureFacade();

        RoomBooking b1 = campus.bookRoom("STF-1", "CR-1", new TimeSlot("Wed", 9, 11), "Lecture", 30);
        RoomBooking b2 = campus.bookRoom("STF-1", "LAB-1", new TimeSlot("Wed", 11, 13), "Lab", 20);
        RoomBooking b3 = campus.bookRoom("STU-1", "SR-1", new TimeSlot("Thu", 15, 17), "Study Group", 4);

        assertTrue(b1 instanceof ClassroomBooking, "ClassroomBookingCreator returns ClassroomBooking product");
        assertTrue(b2 instanceof LabBooking, "LabBookingCreator returns LabBooking product");
        assertTrue(b3 instanceof StudyRoomBooking, "StudyRoomBookingCreator returns StudyRoomBooking product");

        // Student cannot book a Classroom or Lab
        boolean studentBlockedClassroom = false;
        try {
            campus.bookRoom("STU-1", "CR-1", new TimeSlot("Fri", 9, 11), "Party", 10);
        } catch (SecurityException ex) {
            studentBlockedClassroom = true;
        }
        assertTrue(studentBlockedClassroom, "Factory Method denies student access to Classroom booking");

        boolean studentBlockedLab = false;
        try {
            campus.bookRoom("STU-1", "LAB-1", new TimeSlot("Fri", 11, 13), "Gaming", 5);
        } catch (SecurityException ex) {
            studentBlockedLab = true;
        }
        assertTrue(studentBlockedLab, "Factory Method denies student access to Lab booking");

        // Study room > 2 hours rejected
        boolean studyHourLimit = false;
        try {
            campus.bookRoom("STU-1", "SR-1", new TimeSlot("Fri", 9, 12), "Marathon Study", 3);
        } catch (IllegalArgumentException ex) {
            studyHourLimit = true;
        }
        assertTrue(studyHourLimit, "StudyRoomBookingCreator enforces 2-hour reservation limit");

        // Double booking rejected, then allowed after cancellation
        boolean doubleBookBlocked = false;
        try {
            campus.bookRoom("STF-1", "CR-1", new TimeSlot("Wed", 10, 12), "Overlap", 15);
        } catch (IllegalStateException ex) {
            doubleBookBlocked = true;
        }
        assertTrue(doubleBookBlocked, "Overlapping room booking is rejected");

        campus.cancelRoomBooking(b1.getBookingId(), "STF-1");
        RoomBooking b4 = campus.bookRoom("STF-1", "CR-1", new TimeSlot("Wed", 10, 12), "Rebooked", 15);
        assertTrue(b4.isActive(), "Cancelled slot becomes available for subsequent booking");
    }

    private static void testObserverDecouplingAndNotificationStrategies() {
        SmartCampusFacade campus = createFixtureFacade();

        // Custom observer verifying EventBus delivery
        List<EventType> captured = new ArrayList<>();
        CampusEventListener probe = event -> captured.add(event.getType());
        campus.getEventPublisher().subscribe(probe);

        campus.registerForCourse("STU-1", "SE-301");
        List<NotificationMessage> stu1Msgs = campus.getNotificationsForUser("STU-1");
        assertEquals(1, stu1Msgs.size(), "Observer triggers notification on course registration");
        assertEquals(NotificationChannel.EMAIL, stu1Msgs.get(0).getChannel(),
                "Initial EmailNotificationStrategy used for STU-1");

        // Runtime strategy change via user preference
        campus.updatePreferredNotificationChannel("STU-1", NotificationChannel.SMS);
        campus.dropCourse("STU-1", "SE-301");
        stu1Msgs = campus.getNotificationsForUser("STU-1");
        assertEquals(NotificationChannel.SMS, stu1Msgs.get(1).getChannel(),
                "Runtime switch routes next notification via SMSNotificationStrategy");

        // Global strategy override
        campus.setGlobalNotificationOverride(new AppAlertNotificationStrategy());
        campus.registerForCourse("STU-1", "DB-201");
        stu1Msgs = campus.getNotificationsForUser("STU-1");
        assertEquals(NotificationChannel.APP_ALERT, stu1Msgs.get(2).getChannel(),
                "Global override forces AppAlertNotificationStrategy");
        campus.setGlobalNotificationOverride(null);

        // Urgent cancellation triggers dual delivery (primary SMS + APP_ALERT fallback for STF-1)
        RoomBooking rb = campus.bookRoom("STF-1", "CR-1", new TimeSlot("Thu", 9, 11), "Quiz", 20);
        int beforeCancelCount = campus.getNotificationsForUser("STF-1").size();
        campus.cancelRoomBooking(rb.getBookingId(), "STF-1");
        int afterCancelCount = campus.getNotificationsForUser("STF-1").size();
        assertEquals(2, afterCancelCount - beforeCancelCount,
                "Urgent cancellation escalates across primary SMS and App Alert channels");

        assertTrue(captured.contains(EventType.COURSE_REGISTERED) && captured.contains(EventType.BOOKING_CANCELLED),
                "CampusEventPublisher delivered events to custom subscriber");
    }

    private static void testAnalyticsObserverAndStrategies() {
        SmartCampusFacade campus = createFixtureFacade();

        campus.registerForCourse("STU-1", "SE-301");
        campus.registerForCourse("STU-1", "DB-201");
        campus.registerForCourse("STU-2", "DB-201");
        campus.dropCourse("STU-1", "DB-201");

        campus.recordStudentGrade("STF-1", "STU-1", "SE-301", 4.0);
        campus.recordStudentGrade("STF-1", "STU-2", "DB-201", 3.0);

        campus.bookRoom("STF-1", "CR-1", new TimeSlot("Mon", 12, 14), "Seminar", 25);
        campus.bookRoom("STU-1", "SR-1", new TimeSlot("Tue", 10, 12), "Group Study", 3);

        AnalyticsReport popReport = campus.viewAnalytics(new CoursePopularityStrategy());
        assertEquals(2, popReport.getMetrics().get("totalActiveEnrollments"),
                "CoursePopularityStrategy accurately reflects active enrollments after drop");
        assertEquals(1, popReport.getMetrics().get("totalDrops"),
                "CoursePopularityStrategy accurately counts course drops");
        assertEquals("SE-301", popReport.getMetrics().get("topCourseCode"),
                "CoursePopularityStrategy ranks highest-fill active course first");

        AnalyticsReport roomReport = campus.viewAnalytics(new RoomUsageStrategy());
        assertEquals(2, roomReport.getMetrics().get("roomsUsedCount"),
                "RoomUsageStrategy reports 2 of 3 rooms booked");
        assertEquals(2, roomReport.getMetrics().get("totalActiveBookings"),
                "RoomUsageStrategy reports 2 active bookings");

        AnalyticsReport perfReport = campus.viewAnalytics(new StudentPerformanceStrategy());
        assertEquals(3.5, (Double) perfReport.getMetrics().get("overallAverageGpa"),
                "StudentPerformanceStrategy computes exact average GPA (3.5)");
        assertEquals(100.0, (Double) perfReport.getMetrics().get("passRatePercent"),
                "StudentPerformanceStrategy computes 100% pass rate");
    }
}
