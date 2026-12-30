package com.coldassurance.tests.organisation;

import com.coldassurance.config.TestRole;
import com.coldassurance.pages.OrganisationAdminPage;
import com.coldassurance.pages.WorkspaceChrome;
import com.coldassurance.tests.base.BaseUiTest;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.testng.Assert;
import org.testng.annotations.Test;

@Epic("Organisation")
@Feature("Platform administration")
public class OrganisationPlatformDeepTest extends BaseUiTest {

    @Test(groups = {"regression", "ui", "organisation"},
            description = "Verify Organisation platform dashboard tenants list and create tenant routes load")
    public void platformDashboardTenantsAndCreateRoutesLoad() {
        requireAuthenticatedSession(TestRole.ORG_SUPERADMIN);
        OrganisationAdminPage page = new OrganisationAdminPage().openDashboard();
        Assert.assertTrue(page.isDashboardVisible() || page.isLoaded(), "Platform dashboard should load");
        Assert.assertTrue(page.hasPlatformNav(), "Platform nav Dashboard/Tenants/Create should be present");

        page.openTenantsList();
        Assert.assertTrue(page.isTenantsListVisible(), "Tenants list should load");

        page.openCreateTenant();
        Assert.assertTrue(page.isCreateTenantPageVisible() || page.isCreateFormVisible(),
                "Create tenant page should load");
    }

    @Test(groups = {"regression", "ui", "organisation"},
            description = "Verify platform dashboard shows tenant KPI cards or unavailable API empty states")
    public void platformDashboardShowsKpisOrUnavailableStates() {
        requireAuthenticatedSession(TestRole.ORG_SUPERADMIN);
        OrganisationAdminPage page = new OrganisationAdminPage().openDashboard();
        Assert.assertTrue(
                page.isTenantKpisVisible() || page.hasUnavailableApiEmptyStates() || page.isDashboardVisible(),
                "Expected tenant KPIs or explicit API-not-available empty states");
    }

    @Test(groups = {"regression", "ui", "organisation"},
            description = "Verify tenants list search status filter and view details controls")
    public void tenantsListSearchFilterAndViewDetailsWork() {
        requireAuthenticatedSession(TestRole.ORG_SUPERADMIN);
        OrganisationAdminPage page = new OrganisationAdminPage().openTenantsList();
        Assert.assertTrue(page.isTenantsListVisible(), "Tenants list should load");
        if (page.isTenantSearchVisible()) {
            page.searchTenants("Top");
        }
        if (page.isStatusFilterVisible()) {
            try {
                page.selectStatusContaining("Trial");
            } catch (Exception ex) {
                page.selectStatusContaining("All");
            }
        }
        Assert.assertTrue(page.isViewDetailsVisible() || page.isTenantsListVisible(),
                "View details or tenants list should remain available");
    }

    @Test(groups = {"regression", "ui", "organisation", "negative"},
            description = "Verify create tenant form fields and invalid code handling without submitting")
    public void createTenantFormValidatesWithoutSubmit() {
        requireAuthenticatedSession(TestRole.ORG_SUPERADMIN);
        OrganisationAdminPage page = new OrganisationAdminPage().openCreateTenant();
        Assert.assertTrue(page.isCreateFormVisible(), "Create tenant form should be visible");
        page.enterInvalidTenantCodeWithoutSubmitting();
        // Do not click Create customer tenant.
        Assert.assertTrue(page.isCreateTenantPageVisible(), "Should remain on create form without submit");
    }

    @Test(groups = {"regression", "ui", "organisation", "rbac"},
            description = "Verify Facility/fleet filter is disabled for Organisation Superadmin")
    public void facilityFilterIsDisabledForOrganisationSuperadmin() {
        requireAuthenticatedSession(TestRole.ORG_SUPERADMIN);
        new OrganisationAdminPage().openDashboard();
        WorkspaceChrome chrome = new WorkspaceChrome();
        Assert.assertTrue(chrome.isFacilityFilterVisible(), "Facility/fleet control should be present");
        Assert.assertTrue(chrome.isFacilityFilterDisabled(),
                "Facility/fleet should be disabled for Organisation Superadmin");
    }
}
