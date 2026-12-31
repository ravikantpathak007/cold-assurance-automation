package com.coldassurance.pages;

import com.coldassurance.constants.FrameworkEnums.AppRoute;
import com.coldassurance.utils.WaitUtils;
import org.openqa.selenium.By;

/**
 * Incidents & QA module — SPA path {@code #/assurance}.
 */
public class IncidentsAndQAPage extends WorkspacePage {

    private static final By HEADING = By.xpath("//h2[normalize-space()='Incidents & QA']");
    private static final By MONITORING_STATUS =
            By.cssSelector("section.assurance-status[aria-label='Monitoring status'], [aria-label='Monitoring status']");
    private static final By COVERAGE_HEADING =
            By.xpath("//h3[normalize-space()='Coverage and QA outcomes']");
    private static final By RETRY =
            By.xpath("//button[contains(normalize-space(.),'Retry assurance') or contains(normalize-space(.),'Retry')]");

    @Override
    public String expectedHashFragment() {
        return AppRoute.INCIDENTS_AND_QA.path();
    }

    @Override
    public String moduleDisplayName() {
        return AppRoute.INCIDENTS_AND_QA.displayName();
    }

    public IncidentsAndQAPage open() {
        openModule();
        WaitUtils.visible(HEADING);
        return this;
    }

    public boolean isLoaded() {
        return hashMatchesExpected()
                && (isDisplayed(HEADING) || isDisplayed(MONITORING_STATUS) || isModuleShellVisible());
    }

    public boolean isMonitoringStatusVisible() {
        return isDisplayed(MONITORING_STATUS) || isDisplayed(COVERAGE_HEADING);
    }

    public boolean isCoverageHeadingVisible() {
        return isDisplayed(COVERAGE_HEADING);
    }

    public boolean isRetryVisible() {
        return isDisplayed(RETRY);
    }
}
