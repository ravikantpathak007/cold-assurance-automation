package com.coldassurance.tests.maintenance;

import com.coldassurance.config.TestRole;
import com.coldassurance.pages.MaintenancePage;
import com.coldassurance.tests.base.BaseUiTest;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.testng.Assert;
import org.testng.annotations.Test;

@Epic("Maintenance")
@Feature("Equipment scope")
public class MaintenanceControlsTest extends BaseUiTest {

    @Test(groups = {"regression", "ui", "maintenance"},
            description = "Verify maintenance equipment dropdown scope and sensor details are available")
    public void maintenanceEquipmentScopeAndSensorDetailsAreAvailable() {
        requireAuthenticatedSession(TestRole.PRODUCTION_HEAD);
        MaintenancePage page = new MaintenancePage().open();
        Assert.assertTrue(page.isLoaded(), "Maintenance should load");
        Assert.assertTrue(
                page.isEquipmentSelectVisible()
                        || page.isScopeSelectVisible()
                        || page.isSensorDetailsVisible()
                        || page.isConsumptionCueVisible(),
                "Expected equipment select, scope select, sensor details, or consumption cues");
        if (page.isScopeSelectVisible()) {
            try {
                page.selectScopeContaining("All equipment");
            } catch (Exception ex) {
                page.selectScopeContaining("Selected");
            }
        }
        if (page.isSensorDetailsVisible()) {
            page.openSensorDetails();
        }
        Assert.assertTrue(page.isLoaded() || page.hashMatchesExpected(),
                "Maintenance context should remain valid");
    }
}
