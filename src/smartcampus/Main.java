package smartcampus;

import smartcampus.analytics.CoursePopularityStrategy;
import smartcampus.analytics.RoomUsageStrategy;
import smartcampus.analytics.StudentPerformanceStrategy;
import smartcampus.booking.RoomBooking;
import smartcampus.facade.SmartCampusFacade;
import smartcampus.model.Course;
import smartcampus.model.Room;
import smartcampus.model.RoomType;
import smartcampus.model.TimeSlot;
import smartcampus.model.User;
import smartcampus.model.UserRole;
import smartcampus.notification.NotificationChannel;
import smartcampus.notification.SMSNotificationStrategy;

import java.util.List;

/**
 * End-to-end showcase for the Smart Campus Management System demonstrating
 * Facade, Factory Method, Observer, and Strategy GoF design patterns working cohesively.
 */
public class Main {

    public static void main(String[] args) {
        System.out.println("====================================================================");
        System.out.println("   SMART CAMPUS MANAGEMENT SYSTEM - GoF DESIGN PATTERNS DEMO");
        System.out.println("====================================================================\n");

        // [Pattern: Facade] Single cohesive entry point initializes and wires all 4 modules
        SmartCampusFacade campus = new SmartCampusFacade();

        // Seed Users (Students & Staff with distinct Notification Strategies)
        User ali = new User("STU-01", "Ali Raza", "ali.raza@case.edu.pk", "+92-301-1112233",
                UserRole.STUDENT, NotificationChannel.EMAIL);
        User sara = new User("STU-02", "Sara Khan", "sara.khan@case.edu.pk", "+92-321-4445566",
                UserRole.STUDENT, NotificationChannel.APP_ALERT);
        User hamza = new User("STU-03", "Hamza Tariq", "hamza.tariq@case.edu.pk", "+92-333-7778899",
                UserRole.STUDENT, NotificationChannel.SMS);
        User drHameed = new User("STF-01", "Dr. Hameed Ullah Khan", "hameed@case.edu.pk", "+92-300-9990001",
                UserRole.STAFF, NotificationChannel.EMAIL);

        campus.registerUser(ali);
        campus.registerUser(sara);
        campus.registerUser(hamza);
        campus.registerUser(drHameed);

        // Seed Rooms (Classrooms, Labs, Study Rooms)
        campus.addRoom(new Room("CR-101", "Academic Block A", 40, RoomType.CLASSROOM, "Smart Board & Projector"));
        campus.addRoom(new Room("LAB-204", "Computing Wing", 30, RoomType.LAB, "30 Linux Workstations"));
        campus.addRoom(new Room("SR-05", "Central Library", 6, RoomType.STUDY_ROOM, "Whiteboard & Wi-Fi"));

        // Seed Courses
        campus.addCourse(new Course("SE-301", "Software Design & Architecture", "STF-01",
                "Dr. Hameed Ullah Khan", 2, new TimeSlot("Mon", 9, 11), "CR-101"));
        campus.addCourse(new Course("CS-205", "Data Structures & Algorithms", "STF-01",
                "Dr. Hameed Ullah Khan", 30, new TimeSlot("Tue", 11, 13), "CR-101"));
        campus.addCourse(new Course("AI-401", "Machine Learning Lab", "STF-01",
                "Dr. Hameed Ullah Khan", 20, new TimeSlot("Mon", 9, 11), "LAB-204"));

        // --------------------------------------------------------------------
        // MODULE 1: COURSE REGISTRATION (+ Observer -> Notification + Analytics)
        // --------------------------------------------------------------------
        System.out.println("[1] Course Registration Workflow (Facade + Observer + Notification Strategy)");
        campus.registerForCourse("STU-01", "SE-301");
        campus.registerForCourse("STU-02", "SE-301");
        campus.registerForCourse("STU-01", "CS-205");
        campus.registerForCourse("STU-03", "AI-401");

        // Demonstrate clash & drop behavior
        try {
            campus.registerForCourse("STU-01", "AI-401");
        } catch (IllegalStateException ex) {
            System.out.println("  >> BLOCKED (Schedule Clash): " + ex.getMessage());
        }

        // Dynamic Strategy switch for Ali from Email -> SMS before dropping CS-205
        campus.updatePreferredNotificationChannel("STU-01", NotificationChannel.SMS);
        campus.dropCourse("STU-01", "CS-205");

        System.out.println("\n  Ali's Updated Schedule:");
        List<Course> aliSchedule = campus.viewStudentSchedule("STU-01");
        for (Course c : aliSchedule) {
            System.out.println("   - " + c);
        }

        // Record grades for Analytics Student Performance Strategy
        campus.recordStudentGrade("STF-01", "STU-01", "SE-301", 3.85);
        campus.recordStudentGrade("STF-01", "STU-02", "SE-301", 3.60);
        campus.recordStudentGrade("STF-01", "STU-03", "AI-401", 3.90);

        // --------------------------------------------------------------------
        // MODULE 3: ROOM BOOKING SYSTEM (Factory Method + Role Authorization)
        // --------------------------------------------------------------------
        System.out.println("\n[2] Room Booking Workflow (Factory Method + Observer + Notification Strategy)");
        RoomBooking classBooking = campus.bookRoom(
                "STF-01", "CR-101", new TimeSlot("Wed", 10, 12), "SE-301 Pattern Review", 35);
        System.out.println("  >> Created: " + classBooking + " -> " + classBooking.getPolicySummary());

        RoomBooking labBooking = campus.bookRoom(
                "STF-01", "LAB-204", new TimeSlot("Thu", 14, 16), "UML & Java Workshop", 24);
        System.out.println("  >> Created: " + labBooking + " -> " + labBooking.getPolicySummary());

        RoomBooking studyBooking = campus.bookRoom(
                "STU-02", "SR-05", new TimeSlot("Fri", 15, 17), "DP Group Project Sync", 2);
        System.out.println("  >> Created: " + studyBooking + " -> " + studyBooking.getPolicySummary());

        // Enforce Factory Method access rule: Student cannot book a Lab
        try {
            campus.bookRoom("STU-01", "LAB-204", new TimeSlot("Fri", 9, 11), "Unauthorized Lab Use", 5);
        } catch (SecurityException ex) {
            System.out.println("  >> BLOCKED (Role Rule): " + ex.getMessage());
        }

        // Cancel a booking -> triggers urgent notification (Email + App Alert escalation)
        campus.cancelRoomBooking(classBooking.getBookingId(), "STF-01");

        // Demonstrate global Notification Strategy override (e.g., emergency SMS alert mode)
        System.out.println("\n[3] Runtime Notification Strategy Override (Global SMS Mode)");
        campus.setGlobalNotificationOverride(new SMSNotificationStrategy());
        campus.bookRoom("STF-01", "CR-101", new TimeSlot("Wed", 10, 12), "Rescheduled Lecture", 30);
        campus.setGlobalNotificationOverride(null);

        // --------------------------------------------------------------------
        // MODULE 4: ANALYTICS DASHBOARD (Observer Auto-Sync + Strategy Switching)
        // --------------------------------------------------------------------
        System.out.println("\n[4] Analytics Dashboard Reports (Observer Snapshot + Strategy Switching)\n");
        System.out.println(campus.viewAnalytics(new CoursePopularityStrategy()).format());
        System.out.println(campus.viewAnalytics(new RoomUsageStrategy()).format());
        System.out.println(campus.viewAnalytics(new StudentPerformanceStrategy()).format());

        System.out.println("Total Observer Events Processed by Analytics: "
                + campus.getAnalyticsDashboard().getSnapshot().getTotalEventsProcessed());
        System.out.println("Total Notifications Dispatched: "
                + campus.getAllSentNotifications().size());
    }
}
