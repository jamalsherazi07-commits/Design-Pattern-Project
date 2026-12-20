package smartcampus.analytics;

/**
 * GoF Strategy Pattern: Strategy interface for Analytics Dashboard reporting.
 * Allows interchangeable insight algorithms (Course Popularity, Room Usage, Student Performance).
 */
public interface AnalyticsReportStrategy {
    String getReportName();

    AnalyticsReport generateReport(AnalyticsSnapshot snapshot);
}
