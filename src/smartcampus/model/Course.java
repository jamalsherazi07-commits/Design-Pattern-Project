package smartcampus.model;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

/**
 * Domain entity representing an academic course offered during a semester.
 */
public class Course {
    private final String courseCode;
    private final String title;
    private final String instructorId;
    private final String instructorName;
    private final int capacity;
    private final TimeSlot schedule;
    private final String roomId;
    private final Set<String> enrolledStudentIds = new LinkedHashSet<>();
    private final Map<String, Double> studentGrades = new LinkedHashMap<>();

    public Course(String courseCode, String title, String instructorId, String instructorName,
                  int capacity, TimeSlot schedule, String roomId) {
        if (courseCode == null || courseCode.isBlank()) {
            throw new IllegalArgumentException("courseCode must not be blank");
        }
        if (capacity <= 0) {
            throw new IllegalArgumentException("capacity must be positive");
        }
        if (schedule == null) {
            throw new IllegalArgumentException("schedule must not be null");
        }
        this.courseCode = courseCode;
        this.title = title;
        this.instructorId = instructorId;
        this.instructorName = instructorName;
        this.capacity = capacity;
        this.schedule = schedule;
        this.roomId = roomId;
    }

    public String getCourseCode() {
        return courseCode;
    }

    public String getTitle() {
        return title;
    }

    public String getInstructorId() {
        return instructorId;
    }

    public String getInstructorName() {
        return instructorName;
    }

    public int getCapacity() {
        return capacity;
    }

    public TimeSlot getSchedule() {
        return schedule;
    }

    public String getRoomId() {
        return roomId;
    }

    public boolean hasAvailableSeats() {
        return enrolledStudentIds.size() < capacity;
    }

    public boolean isStudentEnrolled(String studentId) {
        return enrolledStudentIds.contains(studentId);
    }

    public boolean addStudent(String studentId) {
        if (!hasAvailableSeats()) {
            return false;
        }
        return enrolledStudentIds.add(studentId);
    }

    public boolean removeStudent(String studentId) {
        return enrolledStudentIds.remove(studentId);
    }

    public Set<String> getEnrolledStudentIds() {
        return Collections.unmodifiableSet(enrolledStudentIds);
    }

    public int getEnrolledCount() {
        return enrolledStudentIds.size();
    }

    public double getFillPercentage() {
        return (enrolledStudentIds.size() * 100.0) / capacity;
    }

    public void recordGrade(String studentId, double gpaPoints) {
        if (gpaPoints < 0.0 || gpaPoints > 4.0) {
            throw new IllegalArgumentException("GPA points must be between 0.0 and 4.0");
        }
        studentGrades.put(studentId, gpaPoints);
    }

    public Map<String, Double> getStudentGrades() {
        return Collections.unmodifiableMap(studentGrades);
    }

    @Override
    public String toString() {
        return String.format("%s - %s (%s, Room %s, %d/%d enrolled)",
                courseCode, title, schedule, roomId, enrolledStudentIds.size(), capacity);
    }
}
