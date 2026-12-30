package com.coldassurance.listeners;

import com.coldassurance.reporting.EmailReportPublisher;
import com.coldassurance.reporting.FailedSuitePublisher;
import com.coldassurance.reporting.HtmlReportGenerator;
import com.coldassurance.reporting.RegressionReportStore;
import com.coldassurance.reporting.TeamsWebhookReportPublisher;
import com.coldassurance.utils.LoggerUtil;
import org.apache.logging.log4j.Logger;
import org.testng.ISuite;
import org.testng.ISuiteListener;
import org.testng.ISuiteResult;
import org.testng.ITestContext;

import java.nio.file.Path;
import java.util.Locale;
import java.util.Optional;

/**
 * After each suite finishes: write HTML report, publish/replace {@code testng-failed.xml},
 * merge failure re-runs into the full regression report, and optionally email / Teams-notify.
 * <p>
 * Failure re-runs always publish the <strong>full</strong> updated regression report
 * ({@code Cold_Assurance_Regression_Suite-report.html}), not a one-case failed-suite report.
 */
public class SuiteReportListener implements ISuiteListener {

    private static final Logger LOG = LoggerUtil.getLogger(SuiteReportListener.class);

    @Override
    public void onFinish(ISuite suite) {
        try {
            int passed = 0;
            int failed = 0;
            int skipped = 0;
            for (ISuiteResult result : suite.getResults().values()) {
                ITestContext ctx = result.getTestContext();
                passed += ctx.getPassedTests().size();
                failed += ctx.getFailedTests().size();
                skipped += ctx.getSkippedTests().size();
            }
            int total = passed + failed + skipped;

            if (total == 0) {
                LOG.error("Suite '{}' finished with 0 recorded results (likely driver/JVM crash). "
                                + "Not overwriting the regression HTML report or posting Teams as PASSED.",
                        suite.getName());
                return;
            }

            FailedSuitePublisher.publish(suite);
            RegressionReportStore.onSuiteFinish(suite);

            String suiteName = suite.getName() == null ? "" : suite.getName();
            boolean failureRerun = suiteName.toLowerCase(Locale.ROOT).contains("failed");

            Path report;
            String publishSuiteName;
            int publishPassed;
            int publishFailed;
            int publishSkipped;

            if (failureRerun) {
                Optional<RegressionReportStore.MergeResult> merge = RegressionReportStore.lastMergeResult();
                if (merge.isPresent()) {
                    report = merge.get().report();
                    publishSuiteName = RegressionReportStore.REGRESSION_SUITE_NAME;
                    publishPassed = merge.get().totals().passed();
                    publishFailed = merge.get().totals().failed();
                    publishSkipped = merge.get().totals().skipped();
                    LOG.info("Failure re-run will publish full regression report totals pass={} fail={} skip={}",
                            publishPassed, publishFailed, publishSkipped);
                } else {
                    // Fallback: still avoid advertising a 1-case suite as the main result.
                    report = RegressionReportStore.REGRESSION_REPORT_FILE.toAbsolutePath();
                    publishSuiteName = RegressionReportStore.REGRESSION_SUITE_NAME;
                    publishPassed = passed;
                    publishFailed = failed;
                    publishSkipped = skipped;
                    LOG.warn("Failure re-run merge missing — publishing existing regression report path {}",
                            report);
                }
            } else {
                report = HtmlReportGenerator.generate(suite);
                publishSuiteName = suite.getName();
                publishPassed = passed;
                publishFailed = failed;
                publishSkipped = skipped;
            }

            EmailReportPublisher.publishIfEnabled(
                    publishSuiteName, report, publishPassed, publishFailed, publishSkipped);
            TeamsWebhookReportPublisher.publishIfEnabled(
                    publishSuiteName, report, publishPassed, publishFailed, publishSkipped);
            LOG.info("Suite reporting complete for '{}' → {} (published as '{}' pass={} fail={} skip={})",
                    suite.getName(), report, publishSuiteName, publishPassed, publishFailed, publishSkipped);
        } catch (Throwable ex) {
            LOG.error("Suite report generation/email failed: {}", ex.toString(), ex);
        }
    }
}
