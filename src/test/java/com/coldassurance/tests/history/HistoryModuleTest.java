package com.coldassurance.tests.history;

import com.coldassurance.config.TestRole;
import com.coldassurance.pages.HistoryPage;
import com.coldassurance.tests.base.BaseUiTest;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.testng.Assert;
import org.testng.annotations.Test;

@Epic("History")
@Feature("Insights history")
public class HistoryModuleTest extends BaseUiTest {

    @Test(groups = {"regression", "ui", "history"},
            description = "Verify the history module loads with asset selector or chart surface")
    @Story("History shell")
    public void historyModuleShowsSelectorOrChartSurface() {
        requireAuthenticatedSession(TestRole.PRODUCTION_HEAD);
        HistoryPage page = new HistoryPage().open();
        Assert.assertTrue(page.isLoaded(), "History page should load");
        Assert.assertTrue(
                page.isAssetSelectorVisible() || page.isChartOrSvgVisible() || page.isRefreshVisible(),
                "Expected asset selector, chart/SVG, or refresh on History");
    }
}
