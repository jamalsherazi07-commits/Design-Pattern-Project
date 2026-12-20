package smartcampus.analytics;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * GoF Strategy Pattern: ConcreteStrategy analyzing course enrollment popularity and drop rates.
 */
public class CoursePopularityStrategy implements AnalyticsReportStrategy {

    @Override
    public String getReportName() {
        return "Course Popularity Report";
    }

    @Override
    public AnalyticsReport generateReport(AnalyticsSnapshot snapshot) {
        List<AnalyticsSnapshot.CourseStat> sorted = new ArrayList<>(snapshot.getCourseStats().values());
        sorted.sort(Comparator.comparingInt((AnalyticsSnapshot.CourseStat c) -> c.activeEnrollments)
                .thenComparingDouble(AnalyticsSnapshot.CourseStat::getFillPercentage)
                .reversed());

        List<String> lines = new ArrayList<>();
        Map<String, Object> metrics = new LinkedHashMap<>();

        if (sorted.isEmpty()) {
            lines.add("No courses registered in analytics snapshot.");
            metrics.put("totalCourses", 0);
            return new AnalyticsReport(getReportName(), lines, metrics);
        }

        int totalActive = 0;
        int totalDrops = 0;
        for (AnalyticsSnapshot.CourseStat stat : sorted) {
            totalActive += stat.activeEnrollments;
            totalDrops += stat.totalDrops;
            lines.add(String.format("%s (%s): %d/%d active (%.1f%% full) | %d total reg | %d drops",
                    stat.courseCode, stat.title, stat.activeEnrollments, stat.capacity,
                    stat.getFillPercentage(), stat.totalRegistrations, stat.totalDrops));
        }

        AnalyticsSnapshot.CourseStat topCourse = sorted.get(0);
        lines.add(String.format("Most Popular Course: %s (%d active students)",
                topCourse.courseCode, topCourse.activeEnrollments));

        metrics.put("totalCourses", sorted.size());
        metrics.put("totalActiveEnrollments", totalActive);
        metrics.put("totalDrops", totalDrops);
        metrics.put("topCourseCode", topCourse.courseCode);
        metrics.put("topCourseEnrollments", topCourse.activeEnrollments);

        return new AnalyticsReport(getReportName(), lines, metrics);
    }
}
