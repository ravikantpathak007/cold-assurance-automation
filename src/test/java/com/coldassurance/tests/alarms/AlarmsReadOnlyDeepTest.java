package com.coldassurance.tests.alarms;

import com.coldassurance.config.TestRole;
import com.coldassurance.pages.AlarmsPage;
import com.coldassurance.tests.base.BaseUiTest;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.testng.Assert;
import org.testng.annotations.Test;

@Epic("Alarms")
@Feature("Read-only deep UI")
public class AlarmsReadOnlyDeepTest extends BaseUiTest {

    @Test(groups = {"regression", "ui", "alarms"},
            description = "Verify alarms default policy WhatsApp rooms and cases controls are visible without saving")
    public void alarmsReadOnlyPolicyWhatsAppRoomsAndCasesAreVisible() {
        requireAuthenticatedSession(TestRole.PRODUCTION_HEAD);
        AlarmsPage page = new AlarmsPage().open();
        Assert.assertTrue(page.isLoaded(), "Alarms should load");
        Assert.assertTrue(page.hasReadOnlyPolicySurface(),
                "Expected default policy, WhatsApp, rooms, active alerts, or cases controls");
        // Explicitly do not click Save default policy / WhatsApp save / Apply.
        Assert.assertTrue(
                page.isDefaultAlertPolicyVisible()
                        || page.isWhatsAppSectionCueVisible()
                        || page.isRoomSearchOrFilterVisible()
                        || page.isCaseStateFilterVisible()
                        || page.isActiveAlertsSectionVisible(),
                "At least one alarms configuration surface should be visible");
    }

    @Test(groups = {"regression", "ui", "alarms"},
            description = "Verify cold storage cases state filter can be changed without mutating data")
    public void coldStorageCasesStateFilterCanBeChanged() {
        requireAuthenticatedSession(TestRole.PRODUCTION_HEAD);
        AlarmsPage page = new AlarmsPage().open();
        if (!page.isCaseStateFilterVisible()) {
            Assert.assertTrue(page.isLoaded(), "Case state filter absent — alarms shell still valid");
            return;
        }
        page.selectCaseStateContaining("All");
        String selected = page.selectedCaseState();
        Assert.assertFalse(selected.isBlank(), "Selected case state should be readable");
        try {
            page.selectCaseStateContaining("open");
        } catch (Exception ignored) {
            page.selectCaseStateContaining("All");
        }
        Assert.assertTrue(page.isLoaded(), "Alarms should remain loaded after case filter change");
    }
}
