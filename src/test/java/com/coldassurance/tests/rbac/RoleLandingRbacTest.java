package com.coldassurance.tests.rbac;

import com.coldassurance.constants.FrameworkEnums.AppRoute;
import com.coldassurance.config.TestRole;
import com.coldassurance.pages.GatewayLoginFlow;
import com.coldassurance.pages.NavigationPage;
import com.coldassurance.pages.OrganisationAdminPage;
import com.coldassurance.pages.TriageBoardPage;
import com.coldassurance.tests.base.BaseUiTest;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.testng.Assert;
import org.testng.annotations.Test;

@Epic("RBAC")
@Feature("Credentialed role landings")
public class RoleLandingRbacTest extends BaseUiTest {

    @Test(groups = {"regression", "ui", "rbac"},
            description = "Verify Production Head can open the operational triage board after sign-in")
    @Story("Production Head landing")
    public void productionHeadCanAccessOperationalTriage() {
        requireAuthenticatedSession(TestRole.PRODUCTION_HEAD);
        Assert.assertTrue(new GatewayLoginFlow().isAuthenticatedShellVisible(),
                "Production Head should land in an authenticated shell");
        TriageBoardPage triage = new TriageBoardPage().open();
        Assert.assertTrue(triage.isLoaded(), "Production Head should access Triage board");
        Assert.assertTrue(new NavigationPage().isNavLinkVisible(AppRoute.TRIAGE_BOARD.displayName())
                        || triage.isBoardSectionVisible(),
                "Operational Triage nav or board should be available");
    }

    @Test(groups = {"regression", "ui", "rbac", "organisation"},
            description = "Verify Organisation Superadmin lands on the organisation portal rather than Triage")
    @Story("Org Superadmin landing")
    public void organisationSuperadminLandsOnOrganisationPortal() {
        requireAuthenticatedSession(TestRole.ORG_SUPERADMIN);
        OrganisationAdminPage org = new OrganisationAdminPage();
        Assert.assertTrue(
                org.isLoaded()
                        || org.isPlatformHomeVisible()
                        || org.isOrganisationHomeHeadingVisible()
                        || new GatewayLoginFlow().isAuthenticatedShellVisible(),
                "Org Superadmin should see organisation/platform shell after sign-in");
        Assert.assertFalse(new NavigationPage().isNavLinkVisible(AppRoute.TRIAGE_BOARD.displayName()),
                "Org Superadmin must not see Triage board operational nav");
    }
}
