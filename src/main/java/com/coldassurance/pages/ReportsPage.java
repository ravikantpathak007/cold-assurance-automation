package com.coldassurance.pages;

import com.coldassurance.constants.FrameworkEnums.AppRoute;
import com.coldassurance.constants.FrameworkEnums.ReportType;
import com.coldassurance.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

import java.util.List;

/**
 * Reports module — SPA path {@code #/insights?section=reports}.
 */
public class ReportsPage extends WorkspacePage {

    private static final By REPORTS_PANEL =
            By.cssSelector("section.insights-reports-panel[aria-label='Reports'], [aria-label='Reports']");
    private static final By GENERATE_HEADING =
            By.xpath("//h3[normalize-space()='Generate & export']");
    private static final By REPORTS_UNAVAILABLE =
            By.xpath("//h3[normalize-space()='Reports unavailable']");
    private static final By HEADING = By.xpath(
            "//h2[normalize-space()='Reports'] | //h1[contains(normalize-space(.),'Reports')]");
    private static final By RUN_REPORT =
            By.xpath("//button[contains(normalize-space(.),'Run report')]");
    private static final By EXPORT_CSV =
            By.xpath("//button[contains(normalize-space(.),'CSV') or contains(normalize-space(.),'Export CSV')]");
    private static final By EXPORT_PDF =
            By.xpath("//button[contains(normalize-space(.),'PDF') or contains(normalize-space(.),'Export PDF')]");
    private static final By NAV_REPORTS = By.linkText("Reports");
    private static final By CLOSE_DIALOG =
            By.xpath("//button[@aria-label='Close' or normalize-space()='Close' or contains(@aria-label,'Close')]");

    /** @deprecated Use {@link ReportType#labels()} instead. */
    @Deprecated
    public static final List<String> REPORT_TYPES = ReportType.labels();

    @Override
    public String expectedHashFragment() {
        return AppRoute.REPORTS.path();
    }

    @Override
    public String moduleDisplayName() {
        return AppRoute.REPORTS.displayName();
    }

    public ReportsPage open() {
        openModule();
        waitForApplicationShell();
        if (!isReportsSurfaceVisible() && isDisplayed(NAV_REPORTS)) {
            click(NAV_REPORTS);
            waitForApplicationShell();
        }
        try {
            WaitUtils.waitFor(java.time.Duration.ofSeconds(10)).until(d -> isReportsSurfaceVisible());
        } catch (Exception ignored) {
            // role-gated or slow load
        }
        return this;
    }

    public boolean isLoaded() {
        return (currentHash().contains("insights") || hashMatchesExpected())
                && (isReportsSurfaceVisible() || isModuleShellVisible());
    }

    public boolean isReportsSurfaceVisible() {
        return isDisplayed(REPORTS_PANEL)
                || isDisplayed(GENERATE_HEADING)
                || isDisplayed(REPORTS_UNAVAILABLE)
                || isDisplayed(HEADING)
                || countReportTypeTiles() > 0;
    }

    public int countReportTypeTiles() {
        int count = 0;
        for (String type : ReportType.labels()) {
            if (!driver().findElements(By.xpath(
                    "//button[contains(normalize-space(.),'" + type + "')]")).isEmpty()) {
                count++;
            }
        }
        return count;
    }

    public ReportsPage openReportType(String typeFragment) {
        By tile = By.xpath("//button[contains(normalize-space(.),'" + typeFragment + "')]");
        click(tile);
        waitForApplicationShell();
        return this;
    }

    public boolean isGeneratorDialogLikelyOpen() {
        return isDisplayed(RUN_REPORT)
                || !driver().findElements(By.cssSelector("[role='dialog'], .persona-report-actions")).isEmpty()
                || isDisplayed(EXPORT_CSV)
                || isDisplayed(EXPORT_PDF);
    }

    public ReportsPage closeDialogIfPresent() {
        List<WebElement> closes = driver().findElements(CLOSE_DIALOG);
        if (!closes.isEmpty() && closes.get(0).isDisplayed()) {
            closes.get(0).click();
            waitForApplicationShell();
        }
        return this;
    }

    public boolean isGenerateExportVisible() {
        return isDisplayed(GENERATE_HEADING) || isDisplayed(REPORTS_PANEL);
    }

    public boolean isReportsUnavailableVisible() {
        return isDisplayed(REPORTS_UNAVAILABLE);
    }

    public boolean isRunReportVisible() {
        return isDisplayed(RUN_REPORT);
    }

    public boolean isCsvExportVisible() {
        return isDisplayed(EXPORT_CSV);
    }

    public boolean isPdfExportVisible() {
        return isDisplayed(EXPORT_PDF);
    }

    public boolean isReportTypeCatalogVisible() {
        return countReportTypeTiles() > 0;
    }
}
