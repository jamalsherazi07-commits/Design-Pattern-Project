package smartcampus.registration;

import smartcampus.model.Course;
import smartcampus.model.User;
import smartcampus.model.UserRole;
import smartcampus.observer.CampusEvent;
import smartcampus.observer.CampusEventPublisher;
import smartcampus.observer.EventType;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Module 1: Course Registration Service.
 * Manages course catalog, student enrollment, dropping, schedule retrieval,
 * and grade recording while acting as an Observer Subject publisher.
 */
public class CourseRegistrationService {
    private final Map<String, Course> courses = new LinkedHashMap<>();
    private final CampusEventPublisher eventPublisher;

    public CourseRegistrationService(CampusEventPublisher eventPublisher) {
        this.eventPublisher = eventPublisher;
    }

    public void addCourse(Course course) {
        if (course == null) {
            throw new IllegalArgumentException("Course must not be null");
        }
        courses.put(course.getCourseCode(), course);
    }

    public Course getCourse(String courseCode) {
        Course course = courses.get(courseCode);
        if (course == null) {
            throw new IllegalArgumentException("Unknown course code: " + courseCode);
        }
        return course;
    }

    public Collection<Course> getAllCourses() {
        return Collections.unmodifiableCollection(courses.values());
    }

    public void registerStudent(User student, String courseCode) {
        if (student == null || student.getRole() != UserRole.STUDENT) {
            throw new SecurityException("Only students can register for courses.");
        }
        Course target = getCourse(courseCode);

        if (target.isStudentEnrolled(student.getUserId())) {
            throw new IllegalStateException(student.getName() + " is already enrolled in " + courseCode);
        }
        if (!target.hasAvailableSeats()) {
            throw new IllegalStateException("Course " + courseCode + " is at full capacity.");
        }
        for (Course existing : getStudentSchedule(student.getUserId())) {
            if (existing.getSchedule().overlaps(target.getSchedule())) {
                throw new IllegalStateException("Schedule clash between " + courseCode
                        + " (" + target.getSchedule() + ") and "
                        + existing.getCourseCode() + " (" + existing.getSchedule() + ")");
            }
        }

        target.addStudent(student.getUserId());

        Map<String, Object> meta = new LinkedHashMap<>();
        meta.put("courseCode", target.getCourseCode());
        meta.put("courseTitle", target.getTitle());
        meta.put("schedule", target.getSchedule().toString());
        meta.put("enrolledCount", target.getEnrolledCount());
        meta.put("capacity", target.getCapacity());

        eventPublisher.publish(new CampusEvent(
                EventType.COURSE_REGISTERED,
                student,
                target.getCourseCode(),
                String.format("%s registered for %s (%s) at %s",
                        student.getName(), target.getCourseCode(), target.getTitle(), target.getSchedule()),
                false,
                meta
        ));
    }

    public void dropStudent(User student, String courseCode) {
        if (student == null || student.getRole() != UserRole.STUDENT) {
            throw new SecurityException("Only students can drop courses.");
        }
        Course target = getCourse(courseCode);
        if (!target.removeStudent(student.getUserId())) {
            throw new IllegalStateException(student.getName() + " is not enrolled in " + courseCode);
        }

        Map<String, Object> meta = new LinkedHashMap<>();
        meta.put("courseCode", target.getCourseCode());
        meta.put("courseTitle", target.getTitle());
        meta.put("enrolledCount", target.getEnrolledCount());
        meta.put("capacity", target.getCapacity());

        eventPublisher.publish(new CampusEvent(
                EventType.COURSE_DROPPED,
                student,
                target.getCourseCode(),
                String.format("%s dropped %s (%s)",
                        student.getName(), target.getCourseCode(), target.getTitle()),
                false,
                meta
        ));
    }

    public List<Course> getStudentSchedule(String studentId) {
        List<Course> schedule = new ArrayList<>();
        for (Course course : courses.values()) {
            if (course.isStudentEnrolled(studentId)) {
                schedule.add(course);
            }
        }
        schedule.sort(Comparator
                .comparing((Course c) -> c.getSchedule().getDay())
                .thenComparingInt(c -> c.getSchedule().getStartHour()));
        return Collections.unmodifiableList(schedule);
    }

    public void recordGrade(User staff, User student, String courseCode, double gpaPoints) {
        if (staff == null || staff.getRole() != UserRole.STAFF) {
            throw new SecurityException("Only staff can record student grades.");
        }
        Course target = getCourse(courseCode);
        if (!target.isStudentEnrolled(student.getUserId())) {
            throw new IllegalStateException("Student " + student.getUserId() + " is not enrolled in " + courseCode);
        }
        target.recordGrade(student.getUserId(), gpaPoints);

        Map<String, Object> meta = new LinkedHashMap<>();
        meta.put("courseCode", target.getCourseCode());
        meta.put("studentId", student.getUserId());
        meta.put("studentName", student.getName());
        meta.put("gpa", gpaPoints);

        eventPublisher.publish(new CampusEvent(
                EventType.GRADE_RECORDED,
                student,
                target.getCourseCode(),
                String.format("Grade %.2f recorded for %s in %s by %s",
                        gpaPoints, student.getName(), target.getCourseCode(), staff.getName()),
                false,
                meta
        ));
    }
}
