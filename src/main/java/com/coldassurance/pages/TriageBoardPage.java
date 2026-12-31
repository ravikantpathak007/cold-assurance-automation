package com.coldassurance.pages;

import com.coldassurance.constants.FrameworkEnums.AppRoute;
import com.coldassurance.constants.FrameworkEnums.TriageColumn;
import com.coldassurance.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Triage board module — SPA path {@code #/operations} (nav name: Triage board).
 * Locators confirmed from the QA SPA bundle ({@code triage-*} classes / aria-labels).
 */
public class TriageBoardPage extends WorkspacePage {

    /** @deprecated Use {@link TriageColumn#title()} instead. */
    @Deprecated
    public static final String COLUMN_NEEDS_ACK = TriageColumn.NEEDS_ACK.title();
    /** @deprecated Use {@link TriageColumn#title()} instead. */
    @Deprecated
    public static final String COLUMN_INVESTIGATING = TriageColumn.INVESTIGATING.title();
    /** @deprecated Use {@link TriageColumn#title()} instead. */
    @Deprecated
    public static final String COLUMN_AWAITING_REVIEW = TriageColumn.AWAITING_REVIEW.title();
    /** @deprecated Use {@link TriageColumn#title()} instead. */
    @Deprecated
    public static final String COLUMN_MONITORING_UNAVAILABLE = TriageColumn.MONITORING_UNAVAILABLE.title();
    /** @deprecated Use {@link TriageColumn#title()} instead. */
    @Deprecated
    public static final String COLUMN_WITHIN_LIMIT = TriageColumn.WITHIN_LIMIT.title();

    private static final By BOARD = By.cssSelector("section.triage-board[aria-label='Triage board']");
    private static final By PAGE_HEADING = By.xpath(
            "//section[contains(@class,'triage-board')]//h2[normalize-space()='Triage board']");
    private static final By SNAPSHOT_CHIP = By.cssSelector(".triage-snapshot-chip[role='status']");
    private static final By REFRESH = By.cssSelector("button.triage-snapshot-refresh[aria-label='Refresh data']");
    private static final By SUMMARY_META = By.cssSelector(".triage-summary-meta");
    private static final By COLUMNS = By.cssSelector("div.triage-columns");
    private static final By COLUMN = By.cssSelector("div.triage-column");
    private static final By CARDS = By.cssSelector("div.triage-card");
    private static final By EMPTY_STATE = By.cssSelector(".triage-empty");
    private static final By OPEN_DETAILS =
            By.xpath("//button[normalize-space()='Open details'] | //a[normalize-space()='Open details']");

    private static final Pattern COUNT_ITEMS = Pattern.compile("(\\d+)\\s+items?", Pattern.CASE_INSENSITIVE);

    @Override
    public String expectedHashFragment() {
        return AppRoute.TRIAGE_BOARD.path();
    }

    @Override
    public String moduleDisplayName() {
        return AppRoute.TRIAGE_BOARD.displayName();
    }

    public TriageBoardPage open() {
        openModule();
        WaitUtils.visible(BOARD);
        return this;
    }

    public boolean isLoaded() {
        return hashMatchesExpected()
                && (isDisplayed(BOARD) || headingVisible("Triage") || isModuleShellVisible());
    }

    public boolean isBoardSectionVisible() {
        return isDisplayed(BOARD) && isDisplayed(PAGE_HEADING);
    }

    public boolean isSnapshotChipVisible() {
        return isDisplayed(SNAPSHOT_CHIP);
    }

    public String snapshotChipText() {
        return textOf(SNAPSHOT_CHIP);
    }

    public boolean isRefreshVisible() {
        return isDisplayed(REFRESH);
    }

    public TriageBoardPage refreshData() {
        click(REFRESH);
        waitForApplicationShell();
        WaitUtils.visible(BOARD);
        return this;
    }

    public boolean isSummaryMetaVisible() {
        return isDisplayed(SUMMARY_META);
    }

    public String summaryMetaText() {
        return textOf(SUMMARY_META);
    }

    public boolean summaryMentionsBreachesOrIncidents() {
        String text = summaryMetaText().toLowerCase();
        return text.contains("breach")
                || text.contains("incident")
                || text.contains("within limit")
                || text.contains("trusted reading");
    }

    public boolean isKanbanVisible() {
        return isDisplayed(COLUMNS) && !driver().findElements(COLUMN).isEmpty();
    }

    public int columnCount() {
        return driver().findElements(COLUMN).size();
    }

    public List<String> columnTitles() {
        List<String> titles = new ArrayList<>();
        for (WebElement column : driver().findElements(COLUMN)) {
            List<WebElement> headings = column.findElements(By.cssSelector(".triage-column-head h3"));
            if (!headings.isEmpty()) {
                titles.add(headings.get(0).getText().trim());
            }
        }
        return titles;
    }

    public boolean hasExpectedKanbanColumns() {
        List<String> titles = columnTitles();
        List<String> expected = Arrays.stream(TriageColumn.values())
                .map(TriageColumn::title)
                .collect(Collectors.toList());
        return titles.containsAll(expected);
    }

    public int columnItemCount(String columnTitle) {
        WebElement column = findColumn(columnTitle);
        List<WebElement> counts = column.findElements(By.cssSelector(".triage-count"));
        if (counts.isEmpty()) {
            return cardCountInColumn(columnTitle);
        }
        String label = counts.get(0).getAttribute("aria-label");
        if (label == null || label.isBlank()) {
            label = counts.get(0).getText();
        }
        Matcher matcher = COUNT_ITEMS.matcher(label);
        if (matcher.find()) {
            return Integer.parseInt(matcher.group(1));
        }
        try {
            return Integer.parseInt(label.trim());
        } catch (NumberFormatException ex) {
            return cardCountInColumn(columnTitle);
        }
    }

    public int cardCountInColumn(String columnTitle) {
        WebElement column = findColumn(columnTitle);
        return column.findElements(By.cssSelector("div.triage-card")).size();
    }

    public int totalVisibleCards() {
        return driver().findElements(CARDS).size();
    }

    public boolean hasEmptyState() {
        return !driver().findElements(EMPTY_STATE).isEmpty();
    }

    public boolean isOpenDetailsAvailable() {
        return !driver().findElements(OPEN_DETAILS).isEmpty();
    }

    public TriageBoardPage openFirstDetailsIfPresent() {
        List<WebElement> buttons = driver().findElements(OPEN_DETAILS);
        if (buttons.isEmpty()) {
            throw new IllegalStateException("No Open details control present on triage board");
        }
        buttons.get(0).click();
        waitForApplicationShell();
        return this;
    }

    private WebElement findColumn(String columnTitle) {
        By locator = By.xpath(
                "//div[contains(@class,'triage-column')][.//h3[normalize-space()='" + columnTitle + "']]");
        return findVisible(locator);
    }
}
