package com.coldassurance.reporting;

import com.coldassurance.config.EnvironmentConfig;
import com.coldassurance.utils.LoggerUtil;
import org.apache.logging.log4j.Logger;
import org.testng.IResultMap;
import org.testng.ISuite;
import org.testng.ISuiteResult;
import org.testng.ITestContext;
import org.testng.ITestResult;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Builds a self-contained HTML execution report for BVT / Regression suites.
 */
public final class HtmlReportGenerator {

    private static final Logger LOG = LoggerUtil.getLogger(HtmlReportGenerator.class);
    private static final DateTimeFormatter TS =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss").withZone(ZoneId.systemDefault());

    private HtmlReportGenerator() {
    }

    public static Path generate(ISuite suite) {
        SuiteStats stats = SuiteStats.from(suite);
        return writeReport(suite.getName(), stats);
    }

    /**
     * Writes / overwrites a named HTML report from an explicit row list
     * (used when merging failure re-runs into the regression report).
     */
    public static Path generateNamed(String suiteName, List<ReportRow> rows) {
        SuiteStats stats = SuiteStats.fromRows(rows);
        return writeReport(suiteName, stats);
    }

    public record ReportRow(String status, String title, long durationMs) {
    }

    private static Path writeReport(String suiteName, SuiteStats stats) {
        String html = render(suiteName, stats);
        try {
            Path dir = Paths.get("reports");
            Files.createDirectories(dir);
            String safeName = suiteName.replaceAll("[^a-zA-Z0-9-_]", "_");
            Path file = dir.resolve(safeName + "-report.html");
            Files.writeString(file, html, StandardCharsets.UTF_8);
            LOG.info("HTML report written: {}", file.toAbsolutePath());
            return file.toAbsolutePath();
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to write HTML report", ex);
        }
    }

    private static String render(String suiteName, SuiteStats stats) {
        EnvironmentConfig env = EnvironmentConfig.get();
        String overall;
        String overallColor;
        if (stats.total() == 0) {
            // Fork/driver crash often leaves an empty suite result — never call that PASSED.
            overall = "INCOMPLETE";
            overallColor = "#b54708";
        } else if (stats.failed > 0) {
            overall = "FAILED";
            overallColor = "#b42318";
        } else if (stats.passed > 0) {
            overall = "PASSED";
            overallColor = "#027a48";
        } else {
            overall = "COMPLETED";
            overallColor = "#475467";
        }

        StringBuilder rows = new StringBuilder();
        for (TestRow row : stats.rows) {
            rows.append("<tr>")
                    .append("<td>").append(esc(row.status)).append("</td>")
                    .append("<td>").append(esc(row.title)).append("</td>")
                    .append("<td>").append(formatCaseDuration(row.durationMs)).append("</td>")
                    .append("</tr>");
        }

        return """
                <!DOCTYPE html>
                <html lang="en">
                <head>
                  <meta charset="UTF-8"/>
                  <title>%s — Cold Assurance Report</title>
                  <style>
                    body{font-family:Segoe UI,Arial,sans-serif;margin:24px;color:#101828;background:#f9fafb}
                    h1{margin:0 0 8px}
                    .meta{color:#475467;margin-bottom:20px}
                    .cards{display:flex;gap:12px;flex-wrap:wrap;margin:16px 0 24px}
                    .card{background:#fff;border:1px solid #eaecf0;border-radius:10px;padding:14px 18px;min-width:120px}
                    .card b{display:block;font-size:22px}
                    .status{display:inline-block;padding:4px 10px;border-radius:999px;color:#fff;background:%s;font-weight:600}
                    table{width:100%%;border-collapse:collapse;background:#fff}
                    th,td{border:1px solid #eaecf0;padding:8px 10px;text-align:left;font-size:14px;vertical-align:top}
                    th{background:#f2f4f7}
                    tr:nth-child(even){background:#fcfcfd}
                  </style>
                </head>
                <body>
                  <h1>%s</h1>
                  <div class="meta">
                    <div>Overall: <span class="status">%s</span></div>
                    <div>Environment: %s | Browser: %s | Generated: %s</div>
                    <div>Base URL: %s</div>
                    <div>Duration: %s</div>
                  </div>
                  <div class="cards">
                    <div class="card">Total<b>%d</b></div>
                    <div class="card">Passed<b style="color:#027a48">%d</b></div>
                    <div class="card">Failed<b style="color:#b42318">%d</b></div>
                    <div class="card">Skipped<b style="color:#b54708">%d</b></div>
                  </div>
                  <table>
                    <thead>
                      <tr><th>Status</th><th>Title</th><th>Duration</th></tr>
                    </thead>
                    <tbody>
                    %s
                    </tbody>
                  </table>
                </body>
                </html>
                """.formatted(
                esc(suiteName),
                overallColor,
                esc(suiteName),
                overall,
                esc(env.environment()),
                esc(env.browser()),
                TS.format(Instant.now()),
                esc(env.baseUrl()),
                formatDuration(stats.durationMs),
                stats.total(),
                stats.passed,
                stats.failed,
                stats.skipped,
                rows
        );
    }

    private static String formatDuration(long ms) {
        Duration d = Duration.ofMillis(ms);
        long minutes = d.toMinutes();
        long seconds = d.minusMinutes(minutes).getSeconds();
        return minutes + "m " + seconds + "s";
    }

    private static String formatCaseDuration(long ms) {
        if (ms < 1000) {
            return ms + " ms";
        }
        double seconds = ms / 1000.0;
        if (seconds < 60) {
            return String.format("%.1f s", seconds);
        }
        long minutes = ms / 60_000;
        double remSeconds = (ms % 60_000) / 1000.0;
        return String.format("%dm %.1fs", minutes, remSeconds);
    }

    private static String esc(String value) {
        if (value == null) {
            return "";
        }
        return value
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }

    /**
     * Prefer TestNG {@code @Test(description=...)} when set; otherwise derive a
     * "Verify ..." title from the method name (and parameters when present).
     */
    static String resolveTitle(ITestResult result) {
        String description = result.getMethod().getDescription();
        String title = (description != null && !description.isBlank())
                ? description.trim()
                : toVerifyTitle(result.getMethod().getMethodName());

        Object[] params = result.getParameters();
        if (params != null && params.length > 0) {
            String detail = Arrays.stream(params)
                    .map(p -> p == null ? "null" : String.valueOf(p))
                    .collect(Collectors.joining(", "));
            title = title + " (" + detail + ")";
        }
        return title;
    }

    static String toVerifyTitle(String methodName) {
        if (methodName == null || methodName.isBlank()) {
            return "Verify the test case";
        }
        String spaced = methodName
                .replaceAll("([a-z])([A-Z])", "$1 $2")
                .replaceAll("([A-Z]+)([A-Z][a-z])", "$1 $2")
                .toLowerCase()
                .trim();
        if (spaced.startsWith("verify ")) {
            return Character.toUpperCase(spaced.charAt(0)) + spaced.substring(1);
        }
        return "Verify " + spaced;
    }

    private record TestRow(String status, String title, long durationMs) {
    }

    private static final class SuiteStats {
        private int passed;
        private int failed;
        private int skipped;
        private long durationMs;
        private final List<TestRow> rows = new ArrayList<>();

        static SuiteStats from(ISuite suite) {
            SuiteStats stats = new SuiteStats();
            long start = Long.MAX_VALUE;
            long end = 0L;

            for (ISuiteResult suiteResult : suite.getResults().values()) {
                ITestContext context = suiteResult.getTestContext();
                start = Math.min(start, context.getStartDate().getTime());
                end = Math.max(end, context.getEndDate().getTime());
                collect(stats, context.getPassedTests(), "PASS");
                collect(stats, context.getFailedTests(), "FAIL");
                collect(stats, context.getSkippedTests(), "SKIP");
            }

            stats.durationMs = end >= start && start != Long.MAX_VALUE ? end - start : 0L;
            stats.rows.sort(Comparator.comparing(TestRow::status).thenComparing(TestRow::title));
            return stats;
        }

        static SuiteStats fromRows(List<ReportRow> reportRows) {
            SuiteStats stats = new SuiteStats();
            for (ReportRow row : reportRows) {
                switch (row.status() == null ? "" : row.status()) {
                    case "PASS" -> stats.passed++;
                    case "FAIL" -> stats.failed++;
                    default -> stats.skipped++;
                }
                stats.rows.add(new TestRow(row.status(), row.title(), row.durationMs()));
                stats.durationMs += Math.max(0L, row.durationMs());
            }
            stats.rows.sort(Comparator.comparing(TestRow::status).thenComparing(TestRow::title));
            return stats;
        }

        private static void collect(SuiteStats stats, IResultMap map, String status) {
            Collection<ITestResult> results = map.getAllResults();
            for (ITestResult result : results) {
                switch (status) {
                    case "PASS" -> stats.passed++;
                    case "FAIL" -> stats.failed++;
                    default -> stats.skipped++;
                }
                stats.rows.add(new TestRow(
                        status,
                        resolveTitle(result),
                        result.getEndMillis() - result.getStartMillis()
                ));
            }
        }

        int total() {
            return passed + failed + skipped;
        }
    }
}
