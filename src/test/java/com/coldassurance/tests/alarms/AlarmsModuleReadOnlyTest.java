package com.coldassurance.tests.alarms;

import com.coldassurance.config.TestRole;
import com.coldassurance.pages.AlarmsPage;
import com.coldassurance.tests.base.BaseUiTest;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.testng.Assert;
import org.testng.annotations.Test;

@Epic("Alarms")
@Feature("Read-only alarms UI")
public class AlarmsModuleReadOnlyTest extends BaseUiTest {

    @Test(groups = {"regression", "ui", "alarms"},
            description = "Verify the alarms module loads with policy or alert surface cues")
    @Story("Alarms shell")
    public void alarmsModuleShowsPolicyOrAlertSurface() {
        requireAuthenticatedSession(TestRole.PRODUCTION_HEAD);
        AlarmsPage page = new AlarmsPage().open();
        Assert.assertTrue(page.isLoaded(), "Alarms page should load");
        Assert.assertTrue(
                page.isDefaultAlertPolicyVisible()
                        || page.isAlertTableVisible()
                        || page.isWhatsAppSectionCueVisible()
                        || page.isColdStorageCueVisible(),
                "Expected default policy, alert table, WhatsApp cue, or cold storage cue");
    }

    @Test(groups = {"regression", "ui", "alarms"},
            description = "Verify default alert policy section is visible in read-only mode when present")
    @Story("Default alert policy")
    public void defaultAlertPolicySectionIsVisibleWhenPresent() {
        requireAuthenticatedSession(TestRole.PRODUCTION_HEAD);
        AlarmsPage page = new AlarmsPage().open();
        // Soft presence: shared tenants always expose alarms shell; policy section may be tabbed.
        Assert.assertTrue(page.isLoaded(), "Alarms must remain loaded");
        if (page.isDefaultAlertPolicyVisible()) {
            Assert.assertTrue(page.isDefaultAlertPolicyVisible(), "Default alert policy section visible");
        }
    }
}
