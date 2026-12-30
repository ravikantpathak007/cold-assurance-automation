package com.coldassurance.reporting;

import com.coldassurance.utils.LoggerUtil;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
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
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Persists the last full regression result snapshot and merges failure re-run outcomes
 * back into the same {@code reports/Cold_Assurance_Regression_Suite-report.html}
 * so totals update in place (e.g. 97/1 → 98/0 after a green failure re-run).
 */
public final class RegressionReportStore {

    public static final Path SNAPSHOT_FILE = Paths.get("reports", "last-regression-snapshot.json");
    public static final Path REGRESSION_REPORT_FILE =
            Paths.get("reports", "Cold_Assurance_Regression_Suite-report.html");
    public static final String REGRESSION_SUITE_NAME = "Cold Assurance Regression Suite";

    private static final Logger LOG = LoggerUtil.getLogger(RegressionReportStore.class);
    private static final ObjectMapper MAPPER = new ObjectMapper()
            .enable(SerializationFeature.INDENT_OUTPUT);
    private static final Pattern HTML_ROW = Pattern.compile(
            "<tr><td>(PASS|FAIL|SKIP)</td><td>(.*?)</td><td>(.*?)</td></tr>",
            Pattern.CASE_INSENSITIVE | Pattern.DOTALL);

    private RegressionReportStore() {
    }

    public record Totals(int passed, int failed, int skipped) {
        public int total() {
            return passed + failed + skipped;
        }
    }

    public record MergeResult(Path report, Totals totals) {
    }

    public static void onSuiteFinish(ISuite suite) {
        String name = suite.getName() == null ? "" : suite.getName();
        String lower = name.toLowerCase(Locale.ROOT);
        boolean failureRerun = lower.contains("failed");
        boolean regression = lower.contains("regression") && !failureRerun;

        if (regression) {
            Snapshot snapshot = Snapshot.fromSuite(suite);
            if (snapshot.cases == null || snapshot.cases.isEmpty()) {
                LOG.warn("Skipping empty regression snapshot/report overwrite for '{}' — "
                        + "preserving previous baseline (suite likely crashed).", suite.getName());
                return;
            }
            snapshot.suiteName = REGRESSION_SUITE_NAME;
            writeSnapshot(snapshot);
            return;
        }

        if (failureRerun) {
            mergeFailureRerun(suite);
        }
    }

    /**
     * After a failure re-run, returns the updated full regression report path + totals
     * (for Teams/email). Empty when merge could not run.
     */
    public static Optional<MergeResult> lastMergeResult() {
        return Optional.ofNullable(LAST_MERGE);
    }

    private static volatile MergeResult LAST_MERGE;

    private static MergeResult mergeFailureRerun(ISuite suite) {
        LAST_MERGE = null;
        Snapshot baseline = loadBaseline().orElse(null);
        if (baseline == null || baseline.cases == null || baseline.cases.isEmpty()) {
            LOG.warn("No regression baseline (snapshot or HTML) found — cannot update "
                    + REGRESSION_REPORT_FILE.getFileName());
            return null;
        }

        // Preserve every baseline row in insertion order; match re-runs by unique key then title.
        List<CaseRecord> mergedCases = new ArrayList<>();
        Map<String, CaseRecord> byKey = new LinkedHashMap<>();
        Map<String, CaseRecord> byTitle = new LinkedHashMap<>();
        for (CaseRecord record : baseline.cases) {
            CaseRecord copy = copyOf(record);
            mergedCases.add(copy);
            byKey.put(copy.key, copy);
            byTitle.put(normalizeTitle(copy.title), copy);
        }

        int updated = 0;
        for (CaseRecord rerun : Snapshot.fromSuite(suite).cases) {
            CaseRecord target = byKey.get(rerun.key);
            if (target == null) {
                target = byTitle.get(normalizeTitle(rerun.title));
            }
            if (target != null) {
                target.status = rerun.status;
                target.title = rerun.title;
                target.durationMs = rerun.durationMs;
                target.key = rerun.key;
                target.className = rerun.className;
                target.methodName = rerun.methodName;
                updated++;
            } else {
                mergedCases.add(rerun);
                byKey.put(rerun.key, rerun);
                byTitle.put(normalizeTitle(rerun.title), rerun);
                updated++;
            }
        }

        Snapshot merged = new Snapshot();
        merged.suiteName = REGRESSION_SUITE_NAME;
        merged.generatedAt = Instant.now().toString();
        merged.note = "Updated after failure re-run of: " + suite.getName();
        merged.cases = mergedCases;
        merged.cases.sort(Comparator.comparing((CaseRecord c) -> c.status).thenComparing(c -> c.title));
        writeSnapshot(merged);

        Path report = HtmlReportGenerator.generateNamed(merged.suiteName, toRows(merged));
        Totals totals = totalsOf(merged);
        LAST_MERGE = new MergeResult(report, totals);
        LOG.info("Updated full regression report after failure re-run ({} case(s) refreshed) → {} "
                        + "[totals pass={} fail={} skip={} total={}]",
                updated, report, totals.passed(), totals.failed(), totals.skipped(), totals.total());
        return LAST_MERGE;
    }

    private static CaseRecord copyOf(CaseRecord source) {
        CaseRecord copy = new CaseRecord();
        copy.key = source.key;
        copy.className = source.className;
        copy.methodName = source.methodName;
        copy.title = source.title;
        copy.status = source.status;
        copy.durationMs = source.durationMs;
        return copy;
    }

    private static Totals totalsOf(Snapshot snapshot) {
        int passed = 0;
        int failed = 0;
        int skipped = 0;
        for (CaseRecord record : snapshot.cases) {
            switch (record.status == null ? "" : record.status) {
                case "PASS" -> passed++;
                case "FAIL" -> failed++;
                default -> skipped++;
            }
        }
        return new Totals(passed, failed, skipped);
    }

    private static Optional<Snapshot> loadBaseline() {
        Optional<Snapshot> fromJson = readSnapshot();
        if (fromJson.isPresent() && fromJson.get().cases != null && !fromJson.get().cases.isEmpty()) {
            return fromJson;
        }
        return readSnapshotFromHtmlReport();
    }

    private static Optional<Snapshot> readSnapshotFromHtmlReport() {
        if (!Files.isRegularFile(REGRESSION_REPORT_FILE)) {
            return Optional.empty();
        }
        try {
            String html = Files.readString(REGRESSION_REPORT_FILE, StandardCharsets.UTF_8);
            Snapshot snapshot = new Snapshot();
            snapshot.suiteName = REGRESSION_SUITE_NAME;
            snapshot.generatedAt = Instant.now().toString();
            snapshot.note = "Bootstrapped from existing HTML report";
            snapshot.cases = new ArrayList<>();
            Matcher matcher = HTML_ROW.matcher(html);
            int index = 0;
            while (matcher.find()) {
                CaseRecord record = new CaseRecord();
                record.status = matcher.group(1).toUpperCase(Locale.ROOT);
                record.title = unescapeHtml(matcher.group(2).trim());
                record.durationMs = parseDurationMs(matcher.group(3).trim());
                record.key = "title:" + normalizeTitle(record.title) + "#" + index++;
                snapshot.cases.add(record);
            }
            if (snapshot.cases.isEmpty()) {
                LOG.warn("Could not parse any rows from {}", REGRESSION_REPORT_FILE.toAbsolutePath());
                return Optional.empty();
            }
            LOG.info("Bootstrapped regression baseline from HTML ({} case(s))", snapshot.cases.size());
            return Optional.of(snapshot);
        } catch (IOException ex) {
            LOG.warn("Could not read {}: {}", REGRESSION_REPORT_FILE, ex.toString());
            return Optional.empty();
        }
    }

    private static String normalizeTitle(String title) {
        if (title == null) {
            return "";
        }
        return title.trim().toLowerCase(Locale.ROOT).replaceAll("\\s+", " ");
    }

    private static String unescapeHtml(String value) {
        return value
                .replace("&amp;", "&")
                .replace("&lt;", "<")
                .replace("&gt;", ">")
                .replace("&quot;", "\"")
                .replace("&#39;", "'");
    }

    private static long parseDurationMs(String text) {
        String value = text == null ? "" : text.trim().toLowerCase(Locale.ROOT);
        try {
            if (value.endsWith("ms")) {
                return Long.parseLong(value.replace("ms", "").trim());
            }
            if (value.contains("m") && value.contains("s")) {
                String[] parts = value.split("m");
                long minutes = Long.parseLong(parts[0].trim());
                double seconds = Double.parseDouble(parts[1].replace("s", "").trim());
                return minutes * 60_000L + Math.round(seconds * 1000.0);
            }
            if (value.endsWith("s")) {
                double seconds = Double.parseDouble(value.replace("s", "").trim());
                return Math.round(seconds * 1000.0);
            }
        } catch (Exception ignored) {
            return 0L;
        }
        return 0L;
    }

    private static void writeSnapshot(Snapshot snapshot) {
        try {
            Files.createDirectories(SNAPSHOT_FILE.getParent());
            MAPPER.writeValue(SNAPSHOT_FILE.toFile(), snapshot);
            LOG.info("Regression snapshot saved → {} ({} case(s))",
                    SNAPSHOT_FILE.toAbsolutePath(),
                    snapshot.cases == null ? 0 : snapshot.cases.size());
        } catch (IOException ex) {
            LOG.error("Could not write regression snapshot: {}", ex.toString(), ex);
        }
    }

    private static Optional<Snapshot> readSnapshot() {
        if (!Files.isRegularFile(SNAPSHOT_FILE)) {
            return Optional.empty();
        }
        try {
            return Optional.of(MAPPER.readValue(SNAPSHOT_FILE.toFile(), Snapshot.class));
        } catch (IOException ex) {
            LOG.warn("Could not read {}: {}", SNAPSHOT_FILE, ex.toString());
            return Optional.empty();
        }
    }

    private static List<HtmlReportGenerator.ReportRow> toRows(Snapshot snapshot) {
        List<HtmlReportGenerator.ReportRow> rows = new ArrayList<>();
        for (CaseRecord record : snapshot.cases) {
            rows.add(new HtmlReportGenerator.ReportRow(record.status, record.title, record.durationMs));
        }
        return rows;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static final class Snapshot {
        public String suiteName;
        public String generatedAt;
        public String note;
        public List<CaseRecord> cases = new ArrayList<>();

        static Snapshot fromSuite(ISuite suite) {
            Snapshot snapshot = new Snapshot();
            snapshot.suiteName = suite.getName();
            snapshot.generatedAt = Instant.now().toString();
            snapshot.cases = new ArrayList<>();
            for (ISuiteResult suiteResult : suite.getResults().values()) {
                ITestContext context = suiteResult.getTestContext();
                collect(snapshot.cases, context.getPassedTests(), "PASS");
                collect(snapshot.cases, context.getFailedTests(), "FAIL");
                collect(snapshot.cases, context.getSkippedTests(), "SKIP");
            }
            snapshot.cases.sort(Comparator.comparing((CaseRecord c) -> c.status).thenComparing(c -> c.title));
            return snapshot;
        }

        private static void collect(List<CaseRecord> out, IResultMap map, String status) {
            Collection<ITestResult> results = map.getAllResults();
            for (ITestResult result : results) {
                CaseRecord record = new CaseRecord();
                record.key = uniqueKey(result);
                record.className = result.getTestClass().getName();
                record.methodName = result.getMethod().getMethodName();
                record.title = HtmlReportGenerator.resolveTitle(result);
                record.status = status;
                record.durationMs = Math.max(0L, result.getEndMillis() - result.getStartMillis());
                out.add(record);
            }
        }

        /**
         * Data-provider invocations share class#method — include parameters so each row stays unique.
         */
        private static String uniqueKey(ITestResult result) {
            String base = result.getTestClass().getName() + "#" + result.getMethod().getMethodName();
            Object[] params = result.getParameters();
            if (params == null || params.length == 0) {
                return base;
            }
            String detail = Arrays.stream(params)
                    .map(p -> p == null ? "null" : String.valueOf(p))
                    .collect(Collectors.joining("|"));
            return base + "#" + detail;
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static final class CaseRecord {
        public String key;
        public String className;
        public String methodName;
        public String title;
        public String status;
        public long durationMs;
    }
}
