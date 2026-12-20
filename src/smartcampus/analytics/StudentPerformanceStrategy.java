package smartcampus.analytics;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * GoF Strategy Pattern: ConcreteStrategy analyzing student GPA, pass rate, and per-course performance.
 */
public class StudentPerformanceStrategy implements AnalyticsReportStrategy {
    private static final double PASS_THRESHOLD_GPA = 2.0;

    @Override
    public String getReportName() {
        return "Student Performance Report";
    }

    @Override
    public AnalyticsReport generateReport(AnalyticsSnapshot snapshot) {
        List<String> lines = new ArrayList<>();
        Map<String, Object> metrics = new LinkedHashMap<>();

        Map<String, List<Double>> studentGrades = snapshot.getStudentGrades();
        if (studentGrades.isEmpty()) {
            lines.add("No student grades recorded yet.");
            metrics.put("gradedRecords", 0);
            return new AnalyticsReport(getReportName(), lines, metrics);
        }

        double sumAll = 0.0;
        int totalGrades = 0;
        int passingCount = 0;
        String topStudentName = "N/A";
        double highestAvg = -1.0;

        for (Map.Entry<String, List<Double>> entry : studentGrades.entrySet()) {
            String studentId = entry.getKey();
            String studentName = snapshot.getStudentNames().getOrDefault(studentId, studentId);
            List<Double> gpas = entry.getValue();

            double studentSum = 0.0;
            for (double g : gpas) {
                studentSum += g;
                sumAll += g;
                totalGrades++;
                if (g >= PASS_THRESHOLD_GPA) {
                    passingCount++;
                }
            }
            double avg = studentSum / gpas.size();
            if (avg > highestAvg) {
                highestAvg = avg;
                topStudentName = studentName;
            }
            lines.add(String.format("Student %s (%s): %d graded course(s), Avg GPA = %.2f",
                    studentName, studentId, gpas.size(), avg));
        }

        for (AnalyticsSnapshot.CourseStat courseStat : snapshot.getCourseStats().values()) {
            if (!courseStat.grades.isEmpty()) {
                double courseAvg = courseStat.grades.stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
                lines.add(String.format("Course %s Average GPA: %.2f (%d graded)",
                        courseStat.courseCode, courseAvg, courseStat.grades.size()));
            }
        }

        double overallAvg = sumAll / totalGrades;
        double passRate = (passingCount * 100.0) / totalGrades;
        lines.add(String.format("Overall GPA: %.2f | Pass Rate (>=2.0): %.1f%% | Top Performer: %s (%.2f)",
                overallAvg, passRate, topStudentName, highestAvg));

        metrics.put("gradedRecords", totalGrades);
        metrics.put("studentsEvaluated", studentGrades.size());
        metrics.put("overallAverageGpa", overallAvg);
        metrics.put("passRatePercent", passRate);
        metrics.put("topStudentName", topStudentName);
        metrics.put("topStudentAvgGpa", highestAvg);

        return new AnalyticsReport(getReportName(), lines, metrics);
    }
}
