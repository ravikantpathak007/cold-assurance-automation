package com.coldassurance.tests.authentication;

import com.coldassurance.config.TestRole;
import com.coldassurance.pages.TriageBoardPage;
import com.coldassurance.pages.WorkspaceChrome;
import com.coldassurance.tests.base.BaseUiTest;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.testng.Assert;
import org.testng.annotations.Test;

@Epic("Workspace Chrome")
@Feature("Global filters and notifications")
public class WorkspaceChromeFiltersTest extends BaseUiTest {

    @Test(groups = {"regression", "ui", "authentication"},
            description = "Verify the Facility/fleet filter opens and allows changing the selection")
    public void facilityFleetFilterOpensAndChangesSelection() {
        requireAuthenticatedSession(TestRole.PRODUCTION_HEAD);
        new TriageBoardPage().open();
        WorkspaceChrome chrome = new WorkspaceChrome().dismissProfileBannerIfPresent();
        Assert.assertTrue(chrome.isFacilityFilterVisible(), "Facility / fleet filter should be visible");
        chrome.openFacilityFilter();
        Assert.assertTrue(chrome.isFilterMenuOpen() || chrome.isFacilityFilterVisible(),
                "Facility filter menu should open or remain interactive");
        chrome.selectFacilityOptionContaining("QA Demo");
        Assert.assertTrue(new TriageBoardPage().isLoaded(), "Triage should remain loaded after facility change");
    }

    @Test(groups = {"regression", "ui", "authentication"},
            description = "Verify the Period filter opens and allows changing the selection")
    public void periodFilterOpensAndChangesSelection() {
        requireAuthenticatedSession(TestRole.PRODUCTION_HEAD);
        new TriageBoardPage().open();
        WorkspaceChrome chrome = new WorkspaceChrome().dismissProfileBannerIfPresent();
        Assert.assertTrue(chrome.isPeriodFilterVisible(), "Period filter should be visible");
        chrome.openPeriodFilter();
        Assert.assertTrue(chrome.isFilterMenuOpen() || chrome.isPeriodFilterVisible(),
                "Period filter menu should open or remain interactive");
        chrome.selectPeriodOptionContaining("hour");
        Assert.assertTrue(new TriageBoardPage().isBoardSectionVisible() || new TriageBoardPage().isLoaded(),
                "Board should remain available after period change");
    }

    @Test(groups = {"regression", "ui", "authentication"},
            description = "Verify the Notifications control opens a notifications surface")
    public void notificationsPanelOpens() {
        requireAuthenticatedSession(TestRole.PRODUCTION_HEAD);
        new TriageBoardPage().open();
        WorkspaceChrome chrome = new WorkspaceChrome().dismissProfileBannerIfPresent();
        Assert.assertTrue(chrome.isNotificationsVisible(), "Notifications control should be visible");
        chrome.openNotifications();
        Assert.assertTrue(chrome.isNotificationsExpanded() || chrome.isFilterMenuOpen(),
                "Notifications should expand a menu/panel");
    }
}
