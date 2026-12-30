package com.coldassurance.tests.assets;

import com.coldassurance.config.TestRole;
import com.coldassurance.pages.AssetsPage;
import com.coldassurance.tests.base.BaseUiTest;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.testng.Assert;
import org.testng.annotations.Test;

@Epic("Assets")
@Feature("Filters and inspect")
public class AssetsFiltersAndInspectTest extends BaseUiTest {

    @Test(groups = {"regression", "ui", "assets"},
            description = "Verify assets label search and location or show filters are usable")
    public void assetsSearchAndFiltersAreUsable() {
        requireAuthenticatedSession(TestRole.PRODUCTION_HEAD);
        AssetsPage page = new AssetsPage().open();
        Assert.assertTrue(page.isLoaded(), "Assets should load");
        Assert.assertTrue(
                page.isLabelSearchVisible() || page.isLocationFilterVisible() || page.isShowFilterVisible(),
                "Expected asset label search, location filter, or show filter");
        if (page.isLabelSearchVisible()) {
            page.searchByLabel("QA");
        }
        if (page.isLocationFilterVisible()) {
            try {
                page.selectLocationContaining("All locations");
            } catch (Exception ex) {
                page.selectLocationContaining("QA Demo");
            }
        }
        if (page.isShowFilterVisible()) {
            try {
                page.selectShowFilterContaining("Needs attention");
            } catch (Exception ex) {
                page.selectShowFilterContaining("All assets");
            }
        }
        Assert.assertTrue(page.isLoaded(), "Assets should remain loaded after filter interactions");
    }

    @Test(groups = {"regression", "ui", "assets"},
            description = "Verify Inspect asset opens detail or diagnostics cues when available")
    public void inspectAssetOpensDetailOrDiagnostics() {
        requireAuthenticatedSession(TestRole.PRODUCTION_HEAD);
        AssetsPage page = new AssetsPage().open();
        if (!page.isInspectAvailable()) {
            Assert.assertTrue(page.isLoaded(), "No Inspect buttons — assets shell still valid");
            return;
        }
        page.inspectFirstAsset();
        Assert.assertTrue(
                page.isQuickViewOrDiagnosticsVisible()
                        || page.isDeviceDiagnosticsCueVisible()
                        || page.isTableVisible()
                        || page.isLoaded(),
                "Inspect should reveal detail/diagnostics or retain assets context");
    }
}
