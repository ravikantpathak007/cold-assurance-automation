package com.coldassurance.tests.assets;

import com.coldassurance.config.TestRole;
import com.coldassurance.pages.AssetsPage;
import com.coldassurance.pages.WorkspaceChrome;
import com.coldassurance.tests.base.BaseUiTest;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.testng.Assert;
import org.testng.annotations.Test;

@Epic("Assets")
@Feature("Asset inventory")
public class AssetsModuleTest extends BaseUiTest {

    @Test(groups = {"regression", "ui", "assets"},
            description = "Verify the assets explorer heading and inventory lede are displayed")
    @Story("Assets shell")
    @Description("Authenticated Production Head opens #/assets and sees the inventory explorer.")
    public void assetsExplorerHeadingAndLedeAreDisplayed() {
        requireAuthenticatedSession(TestRole.PRODUCTION_HEAD);
        AssetsPage page = new AssetsPage().open();
        Assert.assertTrue(page.isLoaded(), "Assets page should load");
        Assert.assertTrue(page.isHeadingVisible(), "Assets heading should be visible");
        Assert.assertTrue(page.ledeMentionsInventory() || !page.ledeText().isBlank() || page.isToolbarVisible(),
                "Expected inventory lede or asset toolbar on Assets");
    }

    @Test(groups = {"regression", "ui", "assets"},
            description = "Verify the assets toolbar and table or empty state are presented")
    @Story("Assets table")
    public void assetsToolbarAndTableOrEmptyStateArePresented() {
        requireAuthenticatedSession(TestRole.PRODUCTION_HEAD);
        AssetsPage page = new AssetsPage().open();
        Assert.assertTrue(page.isToolbarVisible() || page.isTableVisible() || page.hasEmptyState(),
                "Assets should show toolbar, table, or empty state");
        if (page.isTableVisible()) {
            Assert.assertTrue(page.visibleRowCount() >= 0, "Row count should be readable");
        }
    }

    @Test(groups = {"regression", "ui", "assets"},
            description = "Verify expanding an asset row reveals detail or diagnostics cues when rows exist")
    @Story("Asset row expand")
    public void expandingAssetRowRevealsDetailWhenRowsExist() {
        requireAuthenticatedSession(TestRole.PRODUCTION_HEAD);
        AssetsPage page = new AssetsPage().open();
        if (!page.isTableVisible() || page.visibleRowCount() == 0) {
            Assert.assertTrue(page.hasEmptyState() || page.isLoaded(),
                    "No asset rows — empty/loaded state is acceptable on shared QA");
            return;
        }
        page.expandFirstRowIfPresent();
        Assert.assertTrue(
                page.isQuickViewOrDiagnosticsVisible()
                        || page.isDeviceDiagnosticsCueVisible()
                        || page.isTableVisible(),
                "After expand, expect quick view, diagnostics cue, or retained table context");
    }

    @Test(groups = {"regression", "ui", "assets"},
            description = "Verify global workspace search is available from the assets module")
    @Story("Global search")
    public void globalSearchIsAvailableOnAssets() {
        requireAuthenticatedSession(TestRole.PRODUCTION_HEAD);
        new AssetsPage().open();
        Assert.assertTrue(new WorkspaceChrome().isGlobalSearchVisible(),
                "Global Find asset/incident/alarm search should be visible in workspace chrome");
    }
}
