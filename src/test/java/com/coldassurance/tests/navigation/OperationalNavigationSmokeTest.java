package com.coldassurance.tests.navigation;

import com.coldassurance.config.AppRoutes;
import com.coldassurance.config.TestRole;
import com.coldassurance.pages.AdministrationPage;
import com.coldassurance.pages.AlarmsPage;
import com.coldassurance.pages.AssetsPage;
import com.coldassurance.pages.HistoryPage;
import com.coldassurance.pages.IncidentsAndQAPage;
import com.coldassurance.pages.LoginPage;
import com.coldassurance.pages.MaintenancePage;
import com.coldassurance.pages.MapPage;
import com.coldassurance.pages.NavigationPage;
import com.coldassurance.pages.OrganisationAdminPage;
import com.coldassurance.pages.ReportsPage;
import com.coldassurance.pages.TriageBoardPage;
import com.coldassurance.pages.WorkspacePage;
import com.coldassurance.tests.base.BaseUiTest;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

/**
 * Navigation smoke tests.
 * <ul>
 *   <li>Without auth: operational hash routes must present the gateway sign-in gate
 *       (not treated as authenticated module success).</li>
 *   <li>With Cognito credentials (Production Head / Org Superadmin): module shell assertions run.</li>
 * </ul>
 */
@Epic("UI Smoke")
@Feature("Operational navigation")
public class OperationalNavigationSmokeTest extends BaseUiTest {

    @DataProvider(name = "operationalModules")
    public Object[][] operationalModules() {
        return new Object[][]{
                {"Triage board", AppRoutes.TRIAGE_BOARD},
                {"Assets", AppRoutes.ASSETS},
                {"Alarms", AppRoutes.ALARMS},
                {"Incidents & QA", AppRoutes.INCIDENTS_AND_QA},
                {"History", AppRoutes.HISTORY},
                {"Reports", AppRoutes.REPORTS},
                {"Maintenance", AppRoutes.MAINTENANCE},
                {"Map", AppRoutes.MAP},
                {"Administration", AppRoutes.ADMINISTRATION}
        };
    }

    @Test(groups = {"regression", "smoke", "ui", "navigation"}, dataProvider = "operationalModules",
            description = "Verify an unauthenticated operational route shows the sign-in gate")
    @Story("Unauthenticated operational routes show sign-in gate")
    @Description("Deep-linking to confirmed SPA routes without a session must not expose workspace content.")
    public void unauthenticatedOperationalRouteShowsSignInGate(String moduleName, String path) {
        new LoginPage().open();
        NavigationPage navigation = new NavigationPage();
        navigation.navigateToHash(AppRoutes.asHash(path));

        LoginPage loginPage = new LoginPage();
        Assert.assertTrue(
                loginPage.isAuthModalDisplayed() || loginPage.isSignInEntryPointVisible(),
                moduleName + " route " + path
                        + " should show gateway sign-in when unauthenticated. URL="
                        + loginPage.currentUrl());
        log.info("Auth gate confirmed for {} -> {}", moduleName, path);
    }

    @Test(groups = {"bvt", "regression", "smoke", "ui", "navigation"},
            description = "Verify the triage board loads when the user is authenticated")
    @Story("Authenticated Triage Board loads")
    public void triageBoardLoadsWhenAuthenticated() {
        requireAuthenticatedSession(TestRole.PRODUCTION_HEAD);
        Assert.assertTrue(new TriageBoardPage().open().isLoaded(), "Triage board did not load");
    }

    @Test(groups = {"regression", "smoke", "ui", "navigation"},
            description = "Verify the assets page loads when the user is authenticated")
    @Story("Authenticated Assets page loads")
    public void assetsPageLoadsWhenAuthenticated() {
        requireAuthenticatedSession(TestRole.PRODUCTION_HEAD);
        Assert.assertTrue(new AssetsPage().open().isLoaded(), "Assets page did not load");
    }

    @Test(groups = {"regression", "smoke", "ui", "navigation"},
            description = "Verify the alarms page loads when the user is authenticated")
    @Story("Authenticated Alarms page loads")
    public void alarmsPageLoadsWhenAuthenticated() {
        requireAuthenticatedSession(TestRole.PRODUCTION_HEAD);
        Assert.assertTrue(new AlarmsPage().open().isLoaded(), "Alarms page did not load");
    }

    @Test(groups = {"regression", "smoke", "ui", "navigation"},
            description = "Verify the incidents and QA page loads when the user is authenticated")
    @Story("Authenticated Incidents & QA page loads")
    public void incidentsAndQaPageLoadsWhenAuthenticated() {
        requireAuthenticatedSession(TestRole.PRODUCTION_HEAD);
        Assert.assertTrue(new IncidentsAndQAPage().open().isLoaded(),
                "Incidents & QA page did not load");
    }

    @Test(groups = {"regression", "smoke", "ui", "navigation"},
            description = "Verify the history page loads when the user is authenticated")
    @Story("Authenticated History page loads")
    public void historyPageLoadsWhenAuthenticated() {
        requireAuthenticatedSession(TestRole.PRODUCTION_HEAD);
        Assert.assertTrue(new HistoryPage().open().isLoaded(), "History page did not load");
    }

    @Test(groups = {"regression", "smoke", "ui", "navigation"},
            description = "Verify the reports page loads when the user is authenticated")
    @Story("Authenticated Reports page loads")
    public void reportsPageLoadsWhenAuthenticated() {
        requireAuthenticatedSession(TestRole.PRODUCTION_HEAD);
        Assert.assertTrue(new ReportsPage().open().isLoaded(), "Reports page did not load");
    }

    @Test(groups = {"regression", "smoke", "ui", "navigation"},
            description = "Verify the maintenance page loads when the user is authenticated")
    @Story("Authenticated Maintenance page loads")
    public void maintenancePageLoadsWhenAuthenticated() {
        requireAuthenticatedSession(TestRole.PRODUCTION_HEAD);
        Assert.assertTrue(new MaintenancePage().open().isLoaded(), "Maintenance page did not load");
    }

    @Test(groups = {"regression", "smoke", "ui", "navigation"},
            description = "Verify the map page loads when the user is authenticated")
    @Story("Authenticated Map page loads")
    public void mapPageLoadsWhenAuthenticated() {
        requireAuthenticatedSession(TestRole.PRODUCTION_HEAD);
        Assert.assertTrue(new MapPage().open().isLoaded(), "Map page did not load");
    }

    @Test(groups = {"regression", "smoke", "ui", "navigation"},
            description = "Verify the administration page loads when the user is authenticated")
    @Story("Authenticated Administration page loads")
    public void administrationPageLoadsWhenAuthenticated() {
        requireAuthenticatedSession(TestRole.PRODUCTION_HEAD);
        Assert.assertTrue(new AdministrationPage().open().isLoaded(),
                "Administration page did not load");
    }

    @Test(groups = {"regression", "smoke", "ui", "navigation", "organisation"},
            description = "Verify the organisation portal is isolated from operational modules")
    @Story("Organisation Superadmin portal isolation")
    @Description("Signs in as Organisation Superadmin. Verifies platform home "
            + "and absence of operational Triage/Assets nav.")
    public void organisationPortalIsIsolatedFromOperationalModules() {
        requireAuthenticatedSession(TestRole.ORG_SUPERADMIN);
        OrganisationAdminPage orgPage = new OrganisationAdminPage();
        Assert.assertTrue(orgPage.isLoaded() || orgPage.isPlatformHomeVisible()
                        || orgPage.isOrganisationHomeHeadingVisible(),
                "Organisation platform home not visible for Superadmin session. URL="
                        + orgPage.currentUrl());
        Assert.assertTrue(orgPage.isIsolatedFromOperationalNav()
                        || (orgPage.isPlatformHomeVisible()
                        && !new NavigationPage().isNavLinkVisible(AppRoutes.NAME_TRIAGE)),
                "Organisation portal appears to expose operational Triage/Assets navigation");
    }

    @Test(groups = {"regression", "smoke", "ui", "navigation"},
            description = "Verify the confirmed route catalogue covers nine operational modules")
    @Story("Confirmed route catalogue is non-empty")
    @Description("Sanity check that AppRoutes matches SPA bundle discoveries used by page objects.")
    public void confirmedRouteCatalogueCoversNineOperationalModules() {
        WorkspacePage[] pages = {
                new TriageBoardPage(),
                new AssetsPage(),
                new AlarmsPage(),
                new IncidentsAndQAPage(),
                new HistoryPage(),
                new ReportsPage(),
                new MaintenancePage(),
                new MapPage(),
                new AdministrationPage()
        };
        Assert.assertEquals(pages.length, 9, "Expected nine operational module page objects");
        for (WorkspacePage page : pages) {
            Assert.assertFalse(page.expectedHashFragment().isBlank(),
                    "Missing route for " + page.moduleDisplayName());
            Assert.assertFalse(page.moduleDisplayName().isBlank());
        }
    }
}
