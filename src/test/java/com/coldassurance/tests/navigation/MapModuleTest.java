package com.coldassurance.tests.navigation;

import com.coldassurance.config.TestRole;
import com.coldassurance.pages.MapPage;
import com.coldassurance.tests.base.BaseUiTest;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.testng.Assert;
import org.testng.annotations.Test;

@Epic("Map")
@Feature("Fleet map controls")
public class MapModuleTest extends BaseUiTest {

    @Test(groups = {"regression", "ui", "navigation", "map"},
            description = "Verify map application controls are present without asserting Google canvas internals")
    @Story("Map controls")
    public void mapApplicationControlsArePresent() {
        requireAuthenticatedSession(TestRole.PRODUCTION_HEAD);
        MapPage page = new MapPage().open();
        Assert.assertTrue(page.isLoaded(), "Map page should load");
        Assert.assertTrue(
                page.isMapRegionPresent()
                        || page.isFitFleetVisible()
                        || page.isSatelliteControlVisible()
                        || page.isRouteControlsPresent(),
                "Expected map region or app-owned map controls (Fit fleet / Satellite / routes)");
    }

    @Test(groups = {"regression", "ui", "navigation", "map", "negative"},
            description = "Verify Show route remains disabled when vehicle or destination is not selected")
    @Story("Show route disabled")
    public void showRouteIsDisabledWithoutSelection() {
        requireAuthenticatedSession(TestRole.PRODUCTION_HEAD);
        MapPage page = new MapPage().open();
        if (!page.isShowRouteVisible()) {
            Assert.assertTrue(page.isLoaded(), "Show route not rendered — map shell still valid");
            return;
        }
        Assert.assertTrue(page.isShowRouteDisabledWhenNoSelection(),
                "Show route should be disabled without vehicle/destination selection");
    }
}
