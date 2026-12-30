package com.coldassurance.tests.coverage;

import com.coldassurance.config.TestRole;
import com.coldassurance.pages.AdministrationPage;
import com.coldassurance.pages.AlarmsPage;
import com.coldassurance.pages.AssetsPage;
import com.coldassurance.pages.HistoryPage;
import com.coldassurance.pages.IncidentsAndQAPage;
import com.coldassurance.pages.LoginPage;
import com.coldassurance.pages.MaintenancePage;
import com.coldassurance.pages.MapPage;
import com.coldassurance.pages.OrganisationAdminPage;
import com.coldassurance.pages.ProfilePage;
import com.coldassurance.pages.ReportsPage;
import com.coldassurance.pages.TriageBoardPage;
import com.coldassurance.pages.WorkspaceChrome;
import com.coldassurance.pages.inventory.ElementCoverage;
import com.coldassurance.pages.inventory.PageElementCatalogs;
import com.coldassurance.tests.base.BaseUiTest;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.openqa.selenium.By;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Asserts the live-confirmed UI element inventory on each major page.
 * Required controls must be present; optional controls are logged when absent
 * (data / empty-state dependent). Shared-QA mutations are never clicked.
 */
@Epic("UI element coverage")
@Feature("Per-page control inventory")
public class PageElementCoverageTest extends BaseUiTest {

    @Test(groups = {"regression", "ui", "coverage", "smoke"},
            description = "Verify unauthenticated landing page primary elements are present")
    public void landingPageElementsArePresent() {
        new LoginPage().openBaseUrl();
        ElementCoverage.settlePage(By.cssSelector("button.lp-landing-signin"));
        ElementCoverage.assertInventory("Landing", PageElementCatalogs.landingUnauthenticated());
    }

    @Test(groups = {"regression", "ui", "coverage"},
            description = "Verify workspace chrome and main navigation elements for Production Head")
    public void productionHeadChromeAndNavElementsArePresent() {
        requireAuthenticatedSession(TestRole.PRODUCTION_HEAD);
        new TriageBoardPage().open();
        new WorkspaceChrome().dismissProfileBannerIfPresent();
        ElementCoverage.settlePage(By.cssSelector("header.tnt-header"), By.linkText("Triage board"));
        ElementCoverage.assertInventory("Workspace chrome", PageElementCatalogs.workspaceChromeProductionHead());
    }

    @Test(groups = {"regression", "ui", "coverage", "authentication"},
            description = "Verify account menu elements My profile and Sign out")
    public void accountMenuElementsArePresent() {
        requireAuthenticatedSession(TestRole.PRODUCTION_HEAD);
        new TriageBoardPage().open();
        WorkspaceChrome chrome = new WorkspaceChrome().dismissProfileBannerIfPresent().openAccountMenu();
        Assert.assertTrue(chrome.isAccountMenuOpen(), "Account menu should open");
        ElementCoverage.assertInventory("Account menu", PageElementCatalogs.accountMenuOpened());
    }

    @Test(groups = {"regression", "ui", "coverage", "authentication"},
            description = "Verify My profile page form elements are present")
    public void profilePageElementsArePresent() {
        requireAuthenticatedSession(TestRole.PRODUCTION_HEAD);
        new WorkspaceChrome().dismissProfileBannerIfPresent().openMyProfile();
        ProfilePage profile = new ProfilePage();
        if (!profile.isLoaded()) {
            profile.open();
        }
        Assert.assertTrue(profile.isLoaded(), "Profile page should load");
        ElementCoverage.settlePage(
                By.xpath("//h1[contains(.,'profile') or contains(.,'Profile')] | //h2[contains(.,'profile') or contains(.,'Profile')]"),
                By.xpath("//button[contains(normalize-space(.),'Save changes') or @type='submit']"));
        ElementCoverage.assertInventory("Profile", PageElementCatalogs.profilePage());
    }

    @Test(groups = {"regression", "ui", "coverage", "navigation"},
            description = "Verify all Triage board page elements and kanban columns")
    public void triageBoardElementsArePresent() {
        requireAuthenticatedSession(TestRole.PRODUCTION_HEAD);
        new TriageBoardPage().open();
        new WorkspaceChrome().dismissProfileBannerIfPresent();
        ElementCoverage.settlePage(By.cssSelector("section.triage-board"), By.xpath("//h2[normalize-space()='Triage board']"));
        ElementCoverage.assertInventory("Triage board", PageElementCatalogs.triageBoard());
    }

    @Test(groups = {"regression", "ui", "coverage", "assets"},
            description = "Verify all Assets page filter table and toolbar elements")
    public void assetsPageElementsArePresent() {
        requireAuthenticatedSession(TestRole.PRODUCTION_HEAD);
        new AssetsPage().open();
        new WorkspaceChrome().dismissProfileBannerIfPresent();
        ElementCoverage.settlePage(By.xpath("//h2[normalize-space()='Assets']"));
        ElementCoverage.assertInventory("Assets", PageElementCatalogs.assets());
    }

    @Test(groups = {"regression", "ui", "coverage", "alarms"},
            description = "Verify all Alarms page policy WhatsApp rooms and cases elements without saving")
    public void alarmsPageElementsArePresent() {
        requireAuthenticatedSession(TestRole.PRODUCTION_HEAD);
        new AlarmsPage().open();
        new WorkspaceChrome().dismissProfileBannerIfPresent();
        ElementCoverage.settlePage(
                By.xpath("//h2[normalize-space()='Alarms']"),
                By.cssSelector("[aria-label='Alert settings']"),
                By.cssSelector("[aria-label='Active alerts and incidents']"));
        ElementCoverage.assertInventory("Alarms", PageElementCatalogs.alarms());
    }

    @Test(groups = {"regression", "ui", "coverage", "excursions"},
            description = "Verify all Incidents and QA page elements")
    public void incidentsAndQaPageElementsArePresent() {
        requireAuthenticatedSession(TestRole.PRODUCTION_HEAD);
        new IncidentsAndQAPage().open();
        new WorkspaceChrome().dismissProfileBannerIfPresent();
        ElementCoverage.settlePage(By.xpath("//h2[normalize-space()='Incidents & QA']"));
        ElementCoverage.assertInventory("Incidents & QA", PageElementCatalogs.incidentsAndQa());
    }

    @Test(groups = {"regression", "ui", "coverage", "history"},
            description = "Verify all History page selector chart and period elements")
    public void historyPageElementsArePresent() {
        requireAuthenticatedSession(TestRole.PRODUCTION_HEAD);
        new HistoryPage().open();
        new WorkspaceChrome().dismissProfileBannerIfPresent();
        ElementCoverage.settlePage(By.xpath("//h2[normalize-space()='History']"));
        ElementCoverage.assertInventory("History", PageElementCatalogs.history());
    }

    @Test(groups = {"regression", "ui", "coverage", "reports"},
            description = "Verify all Reports page catalog and export surface elements")
    public void reportsPageElementsArePresent() {
        requireAuthenticatedSession(TestRole.PRODUCTION_HEAD);
        new ReportsPage().open();
        new WorkspaceChrome().dismissProfileBannerIfPresent();
        ElementCoverage.settlePage(
                By.cssSelector("[aria-label='Reports']"),
                By.xpath("//h3[normalize-space()='Generate & export']"),
                By.xpath("//h3[normalize-space()='Reports unavailable']"));
        ElementCoverage.assertInventory("Reports", PageElementCatalogs.reports());
    }

    @Test(groups = {"regression", "ui", "coverage", "maintenance"},
            description = "Verify all Maintenance page equipment and scope elements")
    public void maintenancePageElementsArePresent() {
        requireAuthenticatedSession(TestRole.PRODUCTION_HEAD);
        new MaintenancePage().open();
        new WorkspaceChrome().dismissProfileBannerIfPresent();
        ElementCoverage.settlePage(
                By.xpath("//h2[contains(.,'Maintenance')]"),
                By.xpath("//*[contains(normalize-space(.),'No equipment for this plant')]"));
        ElementCoverage.assertInventory("Maintenance", PageElementCatalogs.maintenance());
    }

    @Test(groups = {"regression", "ui", "coverage", "navigation", "map"},
            description = "Verify all Map page layer route and inventory elements")
    public void mapPageElementsArePresent() {
        requireAuthenticatedSession(TestRole.PRODUCTION_HEAD);
        new MapPage().open();
        new WorkspaceChrome().dismissProfileBannerIfPresent();
        ElementCoverage.settlePage(By.xpath("//h2[normalize-space()='Map']"), By.cssSelector("[aria-label='Map controls']"));
        ElementCoverage.assertInventory("Map", PageElementCatalogs.map());
    }

    @Test(groups = {"regression", "ui", "coverage", "plant"},
            description = "Verify all Administration section nav and directory elements")
    public void administrationPageElementsArePresent() {
        requireAuthenticatedSession(TestRole.PRODUCTION_HEAD);
        new AdministrationPage().open();
        new WorkspaceChrome().dismissProfileBannerIfPresent();
        ElementCoverage.settlePage(By.cssSelector("nav.setup-admin-nav"));
        ElementCoverage.assertInventory("Administration", PageElementCatalogs.administration());
    }

    @Test(groups = {"regression", "ui", "coverage", "organisation"},
            description = "Verify Organisation platform dashboard elements")
    public void organisationDashboardElementsArePresent() {
        requireAuthenticatedSession(TestRole.ORG_SUPERADMIN);
        new OrganisationAdminPage().openDashboard();
        ElementCoverage.settlePage(
                By.linkText("Dashboard"),
                By.xpath("//h1[normalize-space()='Dashboard'] | //h2[normalize-space()='Dashboard']"));
        ElementCoverage.assertInventory("Org dashboard", PageElementCatalogs.organisationDashboard());
    }

    @Test(groups = {"regression", "ui", "coverage", "organisation"},
            description = "Verify Organisation tenants list page elements")
    public void organisationTenantsListElementsArePresent() {
        requireAuthenticatedSession(TestRole.ORG_SUPERADMIN);
        new OrganisationAdminPage().openTenantsList();
        ElementCoverage.settlePage(By.xpath("//h1[normalize-space()='Tenants list'] | //h2[normalize-space()='Tenants list']"));
        ElementCoverage.assertInventory("Org tenants list", PageElementCatalogs.organisationTenantsList());
    }

    @Test(groups = {"regression", "ui", "coverage", "organisation"},
            description = "Verify Organisation create tenant form elements without submitting")
    public void organisationCreateTenantElementsArePresent() {
        requireAuthenticatedSession(TestRole.ORG_SUPERADMIN);
        new OrganisationAdminPage().openCreateTenant();
        ElementCoverage.settlePage(
                By.cssSelector("[aria-label='Company / customer name']"),
                By.xpath("//input[contains(@placeholder,'Company') or contains(@placeholder,'customer name')]"));
        ElementCoverage.assertInventory("Org create tenant", PageElementCatalogs.organisationCreateTenant());
    }
}
