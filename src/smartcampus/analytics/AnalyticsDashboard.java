package smartcampus.analytics;

import smartcampus.model.Course;
import smartcampus.model.Room;
import smartcampus.model.RoomType;
import smartcampus.observer.CampusEvent;
import smartcampus.observer.CampusEventListener;

/**
 * Module 4: Analytics Dashboard.
 * Plays two GoF roles simultaneously:
 * 1) Observer (implements CampusEventListener) maintaining live metrics on every campus event.
 * 2) Strategy Context dynamically switching between CoursePopularityStrategy,
 *    RoomUsageStrategy, and StudentPerformanceStrategy.
 */
public class AnalyticsDashboard implements CampusEventListener {
    private final AnalyticsSnapshot snapshot = new AnalyticsSnapshot();
    private AnalyticsReportStrategy currentStrategy;

    public AnalyticsDashboard() {
        this.currentStrategy = new CoursePopularityStrategy();
    }

    public AnalyticsDashboard(AnalyticsReportStrategy initialStrategy) {
        this.currentStrategy = initialStrategy != null ? initialStrategy : new CoursePopularityStrategy();
    }

    public void registerCourseMetadata(Course course) {
        if (course != null) {
            snapshot.ensureCourse(course.getCourseCode(), course.getTitle(), course.getCapacity());
        }
    }

    public void registerRoomMetadata(Room room) {
        if (room != null) {
            snapshot.ensureRoom(room.getRoomId(), room.getType());
        }
    }

    public void setReportStrategy(AnalyticsReportStrategy strategy) {
        if (strategy == null) {
            throw new IllegalArgumentException("AnalyticsReportStrategy must not be null");
        }
        this.currentStrategy = strategy;
    }

    public AnalyticsReportStrategy getCurrentStrategy() {
        return currentStrategy;
    }

    public AnalyticsReport generateReport() {
        return currentStrategy.generateReport(snapshot);
    }

    public AnalyticsReport generateReport(AnalyticsReportStrategy strategy) {
        setReportStrategy(strategy);
        return generateReport();
    }

    public AnalyticsSnapshot getSnapshot() {
        return snapshot;
    }

    @Override
    public void onCampusEvent(CampusEvent event) {
        if (event == null) {
            return;
        }
        snapshot.incrementEventsProcessed();

        switch (event.getType()) {
            case COURSE_REGISTERED: {
                String code = String.valueOf(event.getMeta("courseCode"));
                String title = String.valueOf(event.getMeta("courseTitle"));
                int cap = ((Number) event.getMeta("capacity")).intValue();
                AnalyticsSnapshot.CourseStat stat = snapshot.getOrCreateCourse(code, title, cap);
                stat.activeEnrollments++;
                stat.totalRegistrations++;
                break;
            }
            case COURSE_DROPPED: {
                String code = String.valueOf(event.getMeta("courseCode"));
                String title = String.valueOf(event.getMeta("courseTitle"));
                int cap = ((Number) event.getMeta("capacity")).intValue();
                AnalyticsSnapshot.CourseStat stat = snapshot.getOrCreateCourse(code, title, cap);
                stat.activeEnrollments = Math.max(0, stat.activeEnrollments - 1);
                stat.totalDrops++;
                break;
            }
            case GRADE_RECORDED: {
                String code = String.valueOf(event.getMeta("courseCode"));
                String studentId = String.valueOf(event.getMeta("studentId"));
                String studentName = String.valueOf(event.getMeta("studentName"));
                double gpa = ((Number) event.getMeta("gpa")).doubleValue();
                AnalyticsSnapshot.CourseStat stat = snapshot.getOrCreateCourse(code, code, 1);
                stat.grades.add(gpa);
                snapshot.addStudentGrade(studentId, studentName, gpa);
                break;
            }
            case ROOM_BOOKED: {
                String roomId = String.valueOf(event.getMeta("roomId"));
                RoomType roomType = RoomType.valueOf(String.valueOf(event.getMeta("roomType")));
                String slot = String.valueOf(event.getMeta("timeSlot"));
                AnalyticsSnapshot.RoomStat stat = snapshot.getOrCreateRoom(roomId, roomType);
                stat.activeBookings++;
                stat.totalBookings++;
                stat.bookedSlots.add(slot);
                break;
            }
            case BOOKING_CANCELLED: {
                String roomId = String.valueOf(event.getMeta("roomId"));
                RoomType roomType = RoomType.valueOf(String.valueOf(event.getMeta("roomType")));
                String slot = String.valueOf(event.getMeta("timeSlot"));
                AnalyticsSnapshot.RoomStat stat = snapshot.getOrCreateRoom(roomId, roomType);
                stat.activeBookings = Math.max(0, stat.activeBookings - 1);
                stat.totalCancellations++;
                stat.bookedSlots.remove(slot);
                break;
            }
        }
    }
}
