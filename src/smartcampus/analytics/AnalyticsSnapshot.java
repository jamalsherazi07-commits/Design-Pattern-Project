package smartcampus.analytics;

import smartcampus.model.RoomType;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Live read-only analytics state populated incrementally by AnalyticsDashboard
 * as it observes CampusEvents.
 */
public class AnalyticsSnapshot {

    public static class CourseStat {
        public final String courseCode;
        public final String title;
        public final int capacity;
        public int activeEnrollments;
        public int totalRegistrations;
        public int totalDrops;
        public final List<Double> grades = new ArrayList<>();

        public CourseStat(String courseCode, String title, int capacity) {
            this.courseCode = courseCode;
            this.title = title;
            this.capacity = capacity;
        }

        public double getFillPercentage() {
            return capacity == 0 ? 0.0 : (activeEnrollments * 100.0) / capacity;
        }
    }

    public static class RoomStat {
        public final String roomId;
        public final RoomType roomType;
        public int activeBookings;
        public int totalBookings;
        public int totalCancellations;
        public final List<String> bookedSlots = new ArrayList<>();

        public RoomStat(String roomId, RoomType roomType) {
            this.roomId = roomId;
            this.roomType = roomType;
        }
    }

    private final Map<String, CourseStat> courseStats = new LinkedHashMap<>();
    private final Map<String, RoomStat> roomStats = new LinkedHashMap<>();
    private final Map<String, List<Double>> studentGrades = new LinkedHashMap<>();
    private final Map<String, String> studentNames = new LinkedHashMap<>();
    private int totalEventsProcessed = 0;

    void incrementEventsProcessed() {
        totalEventsProcessed++;
    }

    public int getTotalEventsProcessed() {
        return totalEventsProcessed;
    }

    void ensureCourse(String courseCode, String title, int capacity) {
        courseStats.computeIfAbsent(courseCode,
                code -> new CourseStat(code, title == null ? code : title, Math.max(capacity, 1)));
    }

    void ensureRoom(String roomId, RoomType roomType) {
        roomStats.computeIfAbsent(roomId,
                id -> new RoomStat(id, roomType == null ? RoomType.CLASSROOM : roomType));
    }

    CourseStat getOrCreateCourse(String courseCode, String title, int capacity) {
        ensureCourse(courseCode, title, capacity);
        return courseStats.get(courseCode);
    }

    RoomStat getOrCreateRoom(String roomId, RoomType roomType) {
        ensureRoom(roomId, roomType);
        return roomStats.get(roomId);
    }

    void addStudentGrade(String studentId, String studentName, double gpa) {
        studentNames.put(studentId, studentName);
        studentGrades.computeIfAbsent(studentId, k -> new ArrayList<>()).add(gpa);
    }

    public Map<String, CourseStat> getCourseStats() {
        return Collections.unmodifiableMap(courseStats);
    }

    public Map<String, RoomStat> getRoomStats() {
        return Collections.unmodifiableMap(roomStats);
    }

    public Map<String, List<Double>> getStudentGrades() {
        return Collections.unmodifiableMap(studentGrades);
    }

    public Map<String, String> getStudentNames() {
        return Collections.unmodifiableMap(studentNames);
    }
}
