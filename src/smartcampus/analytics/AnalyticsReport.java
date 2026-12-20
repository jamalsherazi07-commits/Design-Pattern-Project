package smartcampus.analytics;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Value object holding formatted insights and structured metrics produced by an AnalyticsReportStrategy.
 */
public final class AnalyticsReport {
    private final String reportTitle;
    private final LocalDateTime generatedAt;
    private final List<String> lines;
    private final Map<String, Object> metrics;

    public AnalyticsReport(String reportTitle, List<String> lines, Map<String, Object> metrics) {
        this.reportTitle = reportTitle;
        this.generatedAt = LocalDateTime.now();
        this.lines = Collections.unmodifiableList(lines);
        this.metrics = metrics == null
                ? Collections.emptyMap()
                : Collections.unmodifiableMap(new LinkedHashMap<>(metrics));
    }

    public String getReportTitle() {
        return reportTitle;
    }

    public LocalDateTime getGeneratedAt() {
        return generatedAt;
    }

    public List<String> getLines() {
        return lines;
    }

    public Map<String, Object> getMetrics() {
        return metrics;
    }

    public String format() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== ").append(reportTitle).append(" ===\n");
        for (String line : lines) {
            sb.append("  ").append(line).append("\n");
        }
        return sb.toString();
    }

    @Override
    public String toString() {
        return format();
    }
}
