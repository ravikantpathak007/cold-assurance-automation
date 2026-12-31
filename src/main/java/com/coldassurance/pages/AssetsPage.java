package com.coldassurance.pages;

import com.coldassurance.constants.FrameworkEnums.AppRoute;
import com.coldassurance.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

import java.util.List;

/**
 * Assets module — SPA path {@code #/assets}.
 */
public class AssetsPage extends WorkspacePage {

    private static final By HEADING = By.xpath("//h2[normalize-space()='Assets']");
    private static final By LEDE = By.cssSelector(".asset-explorer-lede, .tnt-page-meta.asset-explorer-lede");
    private static final By TOOLBAR = By.cssSelector(".asset-toolbar.asset-filters, .asset-toolbar");
    private static final By TABLE = By.cssSelector("table.asset-table, .asset-table");
    private static final By TABLE_ROWS = By.cssSelector("table.asset-table tbody tr, .asset-explorer-table tbody tr");
    private static final By EMPTY = By.cssSelector(".asset-empty");
    private static final By PAGINATION = By.cssSelector(".asset-pagination");
    private static final By RESULTS = By.cssSelector(".asset-results");
    private static final By QUICK_VIEW = By.cssSelector(".asset-quick-view");
    private static final By DEVICE_DIAGNOSTICS =
            By.xpath("//*[contains(normalize-space(.),'Device diagnostics')]");
    private static final By EXPANDABLE_ROW =
            By.cssSelector("table.asset-table tbody tr button, .asset-table tbody tr [aria-expanded]");
    private static final By LABEL_SEARCH =
            By.cssSelector("input[placeholder*='Asset'], input[placeholder*='storage-area'], input[aria-label*='Asset']");
    private static final By LOCATION_SELECT = By.xpath(
            "//select[contains(.,'All locations') or contains(.,'Bhopal') or contains(.,'Indore')]");
    private static final By SHOW_SELECT = By.xpath(
            "//select[contains(.,'All assets') or contains(.,'Needs attention') or contains(.,'Monitoring gaps')]");
    private static final By INSPECT_BUTTON =
            By.xpath("//button[starts-with(normalize-space(.),'Inspect')]");
    private static final By REFRESH =
            By.xpath("//button[@aria-label='Refresh data' or normalize-space()='Refresh data']");

    @Override
    public String expectedHashFragment() {
        return AppRoute.ASSETS.path();
    }

    @Override
    public String moduleDisplayName() {
        return AppRoute.ASSETS.displayName();
    }

    public AssetsPage open() {
        openModule();
        WaitUtils.visible(HEADING);
        return this;
    }

    public boolean isLoaded() {
        return hashMatchesExpected()
                && (isDisplayed(HEADING) || isDisplayed(TOOLBAR) || isModuleShellVisible());
    }

    public boolean isHeadingVisible() {
        return isDisplayed(HEADING);
    }

    public String ledeText() {
        if (!isDisplayed(LEDE)) {
            return "";
        }
        return textOf(LEDE);
    }

    public boolean ledeMentionsInventory() {
        String text = ledeText().toLowerCase();
        return text.contains("inventory") || text.contains("asset") || text.contains("registered");
    }

    public boolean isToolbarVisible() {
        return isDisplayed(TOOLBAR);
    }

    public boolean isTableVisible() {
        return isDisplayed(TABLE);
    }

    public int visibleRowCount() {
        return driver().findElements(TABLE_ROWS).size();
    }

    public boolean hasEmptyState() {
        return !driver().findElements(EMPTY).isEmpty();
    }

    public boolean isPaginationVisible() {
        return isDisplayed(PAGINATION);
    }

    public boolean isResultsVisible() {
        return isDisplayed(RESULTS);
    }

    public boolean isLabelSearchVisible() {
        return isDisplayed(LABEL_SEARCH);
    }

    public AssetsPage searchByLabel(String query) {
        type(LABEL_SEARCH, query);
        waitForApplicationShell();
        return this;
    }

    public boolean isLocationFilterVisible() {
        return isDisplayed(LOCATION_SELECT);
    }

    public AssetsPage selectLocationContaining(String text) {
        selectByVisibleTextContaining(LOCATION_SELECT, text);
        waitForApplicationShell();
        return this;
    }

    public boolean isShowFilterVisible() {
        return isDisplayed(SHOW_SELECT);
    }

    public AssetsPage selectShowFilterContaining(String text) {
        selectByVisibleTextContaining(SHOW_SELECT, text);
        waitForApplicationShell();
        return this;
    }

    public boolean isInspectAvailable() {
        return !driver().findElements(INSPECT_BUTTON).isEmpty();
    }

    public AssetsPage inspectFirstAsset() {
        List<WebElement> buttons = driver().findElements(INSPECT_BUTTON);
        if (buttons.isEmpty()) {
            throw new IllegalStateException("No Inspect buttons on Assets");
        }
        buttons.get(0).click();
        waitForApplicationShell();
        return this;
    }

    public AssetsPage expandFirstRowIfPresent() {
        List<WebElement> expanders = driver().findElements(EXPANDABLE_ROW);
        if (expanders.isEmpty()) {
            List<WebElement> rows = driver().findElements(TABLE_ROWS);
            if (rows.isEmpty()) {
                throw new IllegalStateException("No asset rows available to expand");
            }
            rows.get(0).click();
        } else {
            expanders.get(0).click();
        }
        waitForApplicationShell();
        return this;
    }

    public boolean isQuickViewOrDiagnosticsVisible() {
        return isDisplayed(QUICK_VIEW)
                || !driver().findElements(DEVICE_DIAGNOSTICS).isEmpty()
                || !driver().findElements(By.cssSelector(".asset-monitor, .asset-evidence")).isEmpty();
    }

    public boolean isDeviceDiagnosticsCueVisible() {
        return !driver().findElements(DEVICE_DIAGNOSTICS).isEmpty();
    }

    public boolean isRefreshVisible() {
        return isDisplayed(REFRESH);
    }

    private void selectByVisibleTextContaining(By selectLocator, String text) {
        WebElement select = findVisible(selectLocator);
        List<WebElement> options = select.findElements(By.tagName("option"));
        for (WebElement option : options) {
            if (option.getText() != null && option.getText().contains(text)) {
                option.click();
                return;
            }
        }
        throw new IllegalStateException("No option containing '" + text + "' in " + selectLocator);
    }
}
