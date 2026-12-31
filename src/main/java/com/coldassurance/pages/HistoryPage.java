package com.coldassurance.pages;

import com.coldassurance.constants.FrameworkEnums.AppRoute;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

import java.util.List;

/**
 * History module — SPA path {@code #/insights}.
 */
public class HistoryPage extends WorkspacePage {

    private static final By HEADING = By.xpath(
            "//h2[normalize-space()='History'] | //h1[contains(normalize-space(.),'History')]");
    private static final By ASSET_SELECTOR =
            By.cssSelector(".insights-asset-selector, .insights-asset-field, .connected-card.insights-asset-selector");
    private static final By ASSET_SELECT =
            By.xpath("//select[contains(.,'Asset') or contains(.,'monitor') or @aria-label='Asset / monitor']");
    private static final By PERIOD_SELECT =
            By.xpath("//select[contains(.,'Reporting period') or preceding::label[contains(.,'Reporting period')]] | //select[contains(.,'day') or contains(.,'7') or contains(.,'30')]");
    private static final By COMPARE_SELECT =
            By.xpath("//select[contains(.,'Site') and (contains(.,'Asset class') or contains(.,'Device model'))]");
    private static final By METRIC_SELECT =
            By.xpath("//select[contains(.,'Temperature') and contains(.,'Power')]");
    private static final By CHART =
            By.cssSelector(".dashboard-chart, .insights-chart, svg");
    private static final By OPEN_REPORTS =
            By.xpath("//a[contains(normalize-space(.),'Open Reports')]");
    private static final By REFRESH =
            By.xpath("//button[normalize-space()='Refresh' or @aria-label='Refresh data']");

    @Override
    public String expectedHashFragment() {
        return AppRoute.HISTORY.path();
    }

    @Override
    public String moduleDisplayName() {
        return AppRoute.HISTORY.displayName();
    }

    public HistoryPage open() {
        openModule();
        waitForApplicationShell();
        return this;
    }

    public boolean isLoaded() {
        return (currentHash().contains("insights") && !currentHash().contains("section=reports"))
                || hashMatchesExpected()
                || isDisplayed(HEADING)
                || isDisplayed(ASSET_SELECTOR)
                || isModuleShellVisible();
    }

    public boolean isAssetSelectorVisible() {
        return isDisplayed(ASSET_SELECTOR) || isDisplayed(ASSET_SELECT);
    }

    public boolean isReportingPeriodVisible() {
        return isDisplayed(PERIOD_SELECT) || findSelectContaining("day") != null || findSelectContaining("30") != null;
    }

    public boolean isCompareByVisible() {
        return isDisplayed(COMPARE_SELECT) || findSelectContaining("Asset class") != null;
    }

    public boolean isMetricSelectVisible() {
        return isDisplayed(METRIC_SELECT) || findSelectContaining("Temperature") != null;
    }

    public HistoryPage selectMetricContaining(String text) {
        WebElement select = findSelectContaining(text);
        if (select == null) {
            throw new IllegalStateException("Metric select not found for " + text);
        }
        selectOptionContaining(select, text);
        waitForApplicationShell();
        return this;
    }

    public HistoryPage selectPeriodContaining(String text) {
        WebElement select = findSelectContaining(text);
        if (select == null && isDisplayed(PERIOD_SELECT)) {
            select = findVisible(PERIOD_SELECT);
        }
        if (select == null) {
            throw new IllegalStateException("Period select not found for " + text);
        }
        selectOptionContaining(select, text);
        waitForApplicationShell();
        return this;
    }

    public boolean isChartOrSvgVisible() {
        return !driver().findElements(CHART).isEmpty();
    }

    public boolean isOpenReportsLinkVisible() {
        return isDisplayed(OPEN_REPORTS);
    }

    public boolean isRefreshVisible() {
        return isDisplayed(REFRESH);
    }

    public boolean hasHistoryControls() {
        return isAssetSelectorVisible()
                || isReportingPeriodVisible()
                || isCompareByVisible()
                || isMetricSelectVisible()
                || isChartOrSvgVisible();
    }

    private WebElement findSelectContaining(String text) {
        List<WebElement> selects = driver().findElements(By.tagName("select"));
        for (WebElement select : selects) {
            try {
                if (!select.isDisplayed()) {
                    continue;
                }
                if (select.getText() != null && select.getText().contains(text)) {
                    return select;
                }
            } catch (Exception ignored) {
                // stale
            }
        }
        return null;
    }

    private void selectOptionContaining(WebElement select, String text) {
        for (WebElement option : select.findElements(By.tagName("option"))) {
            if (option.getText() != null && option.getText().contains(text)) {
                option.click();
                return;
            }
        }
        throw new IllegalStateException("No option containing " + text);
    }
}
