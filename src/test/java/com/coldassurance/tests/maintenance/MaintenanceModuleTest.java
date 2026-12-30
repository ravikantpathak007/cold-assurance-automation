package com.coldassurance.tests.maintenance;

import com.coldassurance.config.TestRole;
import com.coldassurance.pages.MaintenancePage;
import com.coldassurance.tests.base.BaseUiTest;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.testng.Assert;
import org.testng.annotations.Test;

@Epic("Maintenance")
@Feature("Maintenance & energy")
public class MaintenanceModuleTest extends BaseUiTest {

    @Test(groups = {"regression", "ui", "maintenance"},
            description = "Verify the maintenance module loads with equipment or consumption cues")
    public void maintenanceModuleShowsEquipmentOrConsumptionCues() {
        requireAuthenticatedSession(TestRole.PRODUCTION_HEAD);
        MaintenancePage page = new MaintenancePage().open();
        Assert.assertTrue(page.isLoaded(), "Maintenance page should load");
        Assert.assertTrue(
                page.isEquipmentScopeVisible()
                        || page.isConsumptionCueVisible()
                        || page.isRefreshVisible(),
                "Expected equipment scope, consumption, or refresh on Maintenance");
    }
}
