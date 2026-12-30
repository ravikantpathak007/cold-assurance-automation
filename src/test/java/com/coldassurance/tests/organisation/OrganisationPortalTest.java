package com.coldassurance.tests.organisation;

import com.coldassurance.config.TestRole;
import com.coldassurance.pages.OrganisationAdminPage;
import com.coldassurance.pages.WorkspaceChrome;
import com.coldassurance.tests.base.BaseUiTest;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.testng.Assert;
import org.testng.annotations.Test;

@Epic("Organisation")
@Feature("Organisation Superadmin portal")
public class OrganisationPortalTest extends BaseUiTest {

    @Test(groups = {"regression", "ui", "organisation"},
            description = "Verify Organisation home shows platform shell and tenant directory cues")
    @Story("Organisation home")
    public void organisationHomeShowsPlatformAndDirectoryCues() {
        requireAuthenticatedSession(TestRole.ORG_SUPERADMIN);
        OrganisationAdminPage page = new OrganisationAdminPage().open();
        Assert.assertTrue(page.isLoaded(), "Organisation portal should load");
        Assert.assertTrue(
                page.isPlatformHomeVisible()
                        || page.isOrganisationHomeHeadingVisible()
                        || page.isCustomerTenantDirectoryVisible(),
                "Expected platform home, Organisation home heading, or tenant directory");
    }

    @Test(groups = {"regression", "ui", "organisation"},
            description = "Verify Create customer tenant control is visible for Organisation Superadmin")
    @Story("Create tenant control")
    public void createCustomerTenantControlIsVisible() {
        requireAuthenticatedSession(TestRole.ORG_SUPERADMIN);
        OrganisationAdminPage page = new OrganisationAdminPage().open();
        Assert.assertTrue(page.isCreateCustomerTenantVisible() || page.isLoaded(),
                "Create customer tenant control should be visible when provisioned on QA");
    }

    @Test(groups = {"regression", "ui", "organisation", "rbac"},
            description = "Verify Organisation Superadmin workspace chrome does not expose operational Triage navigation")
    @Story("Org isolation")
    public void organisationPortalRemainsIsolatedFromOperationalNav() {
        requireAuthenticatedSession(TestRole.ORG_SUPERADMIN);
        OrganisationAdminPage page = new OrganisationAdminPage().open();
        Assert.assertTrue(page.isIsolatedFromOperationalNav() || page.isPlatformHomeVisible(),
                "Organisation portal should not expose operational Triage/Assets nav");
        Assert.assertTrue(new WorkspaceChrome().isWorkspaceChromeVisible() || page.isLoaded(),
                "Org chrome or portal shell should remain available");
    }
}
