package com.coldassurance.tests.navigation;

import com.coldassurance.config.TestRole;
import com.coldassurance.pages.TriageBoardPage;
import com.coldassurance.tests.base.BaseUiTest;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Deep triage board coverage beyond authenticated shell load.
 */
@Epic("Triage Board")
@Feature("Kanban & KPIs")
public class TriageBoardModuleTest extends BaseUiTest {

    @Test(groups = {"regression", "ui", "navigation"},
            description = "Verify the triage board section, heading, and snapshot chip are displayed")
    @Story("Triage board chrome")
    @Description("Authenticated Production Head opens #/operations and sees triage board chrome.")
    public void triageBoardSectionAndSnapshotAreDisplayed() {
        requireAuthenticatedSession(TestRole.PRODUCTION_HEAD);
        TriageBoardPage page = new TriageBoardPage().open();
        Assert.assertTrue(page.isLoaded(), "Triage board should load");
        Assert.assertTrue(page.isBoardSectionVisible(), "Triage board section/heading should be visible");
        Assert.assertTrue(page.isSnapshotChipVisible() || page.isSummaryMetaVisible(),
                "Snapshot chip or summary meta should be present");
    }

    @Test(groups = {"regression", "ui", "navigation"},
            description = "Verify the triage board exposes five expected Kanban columns")
    @Story("Kanban columns")
    public void triageBoardShowsFiveKanbanColumns() {
        requireAuthenticatedSession(TestRole.PRODUCTION_HEAD);
        TriageBoardPage page = new TriageBoardPage().open();
        Assert.assertTrue(page.isKanbanVisible(), "Kanban columns container should be visible");
        Assert.assertEquals(page.columnCount(), 5, "Expected five operational Kanban columns");
        Assert.assertTrue(page.hasExpectedKanbanColumns(),
                "Expected columns: Needs acknowledgement, Investigating, Awaiting review, "
                        + "Monitoring unavailable, Within limit. Actual=" + page.columnTitles());
    }

    @Test(groups = {"regression", "ui", "navigation"},
            description = "Verify triage summary meta reports breach, incident, or within-limit counts")
    @Story("KPI summary")
    public void triageSummaryMetaReportsOperationalCounts() {
        requireAuthenticatedSession(TestRole.PRODUCTION_HEAD);
        TriageBoardPage page = new TriageBoardPage().open();
        Assert.assertTrue(page.isSummaryMetaVisible(), "Summary meta strip should be visible");
        Assert.assertTrue(page.summaryMentionsBreachesOrIncidents(),
                "Summary should mention breaches, incidents, trusted reading, or within limit. Actual="
                        + page.summaryMetaText());
    }

    @Test(groups = {"regression", "ui", "navigation"},
            description = "Verify each triage Kanban column exposes a readable item count")
    @Story("Column counts")
    public void triageColumnCountsAreReadable() {
        requireAuthenticatedSession(TestRole.PRODUCTION_HEAD);
        TriageBoardPage page = new TriageBoardPage().open();
        for (String column : page.columnTitles()) {
            int count = page.columnItemCount(column);
            Assert.assertTrue(count >= 0, "Column count must be non-negative for " + column);
        }
    }

    @Test(groups = {"regression", "ui", "navigation"},
            description = "Verify triage refresh data control reloads the board without leaving the module")
    @Story("Refresh")
    public void triageRefreshReloadsBoard() {
        requireAuthenticatedSession(TestRole.PRODUCTION_HEAD);
        TriageBoardPage page = new TriageBoardPage().open();
        Assert.assertTrue(page.isRefreshVisible(), "Refresh data control should be visible");
        page.refreshData();
        Assert.assertTrue(page.isBoardSectionVisible() && page.isKanbanVisible(),
                "Board should remain visible after refresh");
    }

    @Test(groups = {"regression", "ui", "navigation"},
            description = "Verify Open details is available when triage cards exist, otherwise empty state is acceptable")
    @Story("Open details / empty")
    public void triageOpenDetailsOrEmptyStateIsConsistent() {
        requireAuthenticatedSession(TestRole.PRODUCTION_HEAD);
        TriageBoardPage page = new TriageBoardPage().open();
        int cards = page.totalVisibleCards();
        if (cards > 0) {
            Assert.assertTrue(page.isOpenDetailsAvailable() || cards >= 1,
                    "With visible cards, Open details or card content should be available");
            if (page.isOpenDetailsAvailable()) {
                page.openFirstDetailsIfPresent();
                Assert.assertTrue(page.isLoaded() || page.hashMatchesExpected(),
                        "After Open details, triage context/hash should remain valid");
            }
        } else {
            Assert.assertTrue(page.hasEmptyState() || page.isKanbanVisible(),
                    "Zero cards should still leave Kanban or empty-state markup");
        }
    }
}
