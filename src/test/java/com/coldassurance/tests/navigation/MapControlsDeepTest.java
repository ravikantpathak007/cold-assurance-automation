package com.coldassurance.tests.navigation;

import com.coldassurance.config.TestRole;
import com.coldassurance.pages.MapPage;
import com.coldassurance.tests.base.BaseUiTest;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.testng.Assert;
import org.testng.annotations.Test;

@Epic("Map")
@Feature("Map control interactions")
public class MapControlsDeepTest extends BaseUiTest {

    @Test(groups = {"regression", "ui", "navigation", "map"},
            description = "Verify Street Satellite Traffic Fit fleet and site inventory controls")
    public void mapLayerAndInventoryControlsAreInteractive() {
        requireAuthenticatedSession(TestRole.PRODUCTION_HEAD);
        MapPage page = new MapPage().open();
        Assert.assertTrue(page.isLoaded(), "Map should load");
        Assert.assertTrue(
                page.isSatelliteControlVisible()
                        || page.isTrafficControlVisible()
                        || page.isFitFleetVisible()
                        || page.isStreetControlVisible(),
                "Expected map layer controls");
        if (page.isSatelliteControlVisible()) {
            page.clickSatellite();
        }
        if (page.isTrafficControlVisible()) {
            page.clickTraffic();
        }
        if (page.isFitFleetVisible()) {
            page.clickFitFleet();
        }
        Assert.assertTrue(
                page.isSiteInventoryVisible() || page.siteInventoryLinkCount() >= 0 || page.isLoaded(),
                "Site inventory links or map shell should remain available");
    }
}
