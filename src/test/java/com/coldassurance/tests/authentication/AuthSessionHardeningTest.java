package com.coldassurance.tests.authentication;

import com.coldassurance.constants.FrameworkEnums.AppRoute;
import com.coldassurance.config.TestRole;
import com.coldassurance.pages.GatewayLoginFlow;
import com.coldassurance.pages.LoginPage;
import com.coldassurance.pages.TriageBoardPage;
import com.coldassurance.pages.WorkspaceChrome;
import com.coldassurance.tests.base.BaseUiTest;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Session hardening beyond landing smoke: modal close, logout, deep-link after logout, refresh.
 */
@Epic("Authentication")
@Feature("Session hardening")
public class AuthSessionHardeningTest extends BaseUiTest {

    @Test(groups = {"regression", "smoke", "ui", "authentication", "negative"},
            description = "Verify the sign-in modal can be opened and closed without authenticating")
    @Story("Auth modal dismiss")
    @Description("Landing Sign in opens the gateway modal; close returns to the landing shell.")
    public void signInModalCanBeDismissed() {
        LoginPage loginPage = new LoginPage().open().openSignInModal();
        Assert.assertTrue(loginPage.isAuthModalDisplayed(), "Auth modal should open");
        loginPage.closeSignInModal();
        Assert.assertTrue(loginPage.isAuthModalClosed() || loginPage.isSignInEntryPointVisible(),
                "Auth modal should close and landing Sign in remain available");
        Assert.assertTrue(loginPage.isLandingPageLoaded(), "Landing page should remain usable");
    }

    @Test(groups = {"regression", "ui", "authentication"},
            description = "Verify landing marketing CTAs remain visible alongside the sign-in entry")
    @Story("Landing CTAs")
    public void landingMarketingControlsAreVisible() {
        LoginPage loginPage = new LoginPage().open();
        Assert.assertTrue(loginPage.isLandingPageLoaded(), "Landing must load");
        Assert.assertTrue(loginPage.isRequestDemoVisible() || loginPage.isExploreReadingsVisible(),
                "Expected Request a demo and/or Explore the readings on the landing page");
    }

    @Test(groups = {"regression", "smoke", "ui", "authentication", "e2e"},
            description = "Verify sign-out returns the user to the unauthenticated landing experience")
    @Story("Logout")
    @Description("Production Head signs in, opens account menu, signs out, and sees landing Sign in.")
    public void signOutReturnsToLanding() {
        requireAuthenticatedSession(TestRole.PRODUCTION_HEAD);
        Assert.assertTrue(new GatewayLoginFlow().isAuthenticatedShellVisible(),
                "Expected authenticated shell before sign-out");

        LoginPage landing = new WorkspaceChrome().signOut();
        Assert.assertTrue(landing.isSignInEntryPointVisible() || new WorkspaceChrome().isSignedOut(),
                "Landing Sign in should be visible after Sign out");
    }

    @Test(groups = {"regression", "ui", "authentication", "e2e", "negative"},
            description = "Verify a protected triage deep-link shows the sign-in gate after logout")
    @Story("Post-logout deep link")
    public void protectedRouteRequiresSignInAfterLogout() {
        requireAuthenticatedSession(TestRole.PRODUCTION_HEAD);
        new WorkspaceChrome().signOut();

        new TriageBoardPage().openModule();
        LoginPage loginPage = new LoginPage();
        Assert.assertTrue(
                loginPage.isAuthModalDisplayed() || loginPage.isSignInEntryPointVisible(),
                "Deep-link to " + AppRoute.TRIAGE_BOARD.path()
                        + " after logout must show the gateway sign-in gate");
    }

    @Test(groups = {"regression", "ui", "authentication"},
            description = "Verify an authenticated session survives a browser refresh")
    @Story("Refresh while authenticated")
    public void authenticatedSessionSurvivesBrowserRefresh() {
        requireAuthenticatedSession(TestRole.PRODUCTION_HEAD);
        GatewayLoginFlow flow = new GatewayLoginFlow();
        Assert.assertTrue(flow.isAuthenticatedShellVisible(), "Shell should be visible before refresh");

        driver().navigate().refresh();
        flow.waitForApplicationShell();

        Assert.assertTrue(flow.isAuthenticatedShellVisible()
                        || new WorkspaceChrome().isWorkspaceChromeVisible(),
                "Authenticated workspace chrome should remain after refresh");
        Assert.assertFalse(new LoginPage().isSignInEntryPointVisible(),
                "Landing Sign in should not reappear while the session is valid");
    }

    @Test(groups = {"regression", "ui", "authentication", "rbac"},
            description = "Verify the account menu exposes identity and My profile for an authenticated user")
    @Story("Account menu")
    public void accountMenuShowsIdentityAndProfile() {
        requireAuthenticatedSession(TestRole.PRODUCTION_HEAD);
        WorkspaceChrome chrome = new WorkspaceChrome();
        Assert.assertTrue(chrome.isWorkspaceChromeVisible(), "Workspace chrome/avatar should be visible");
        chrome.openAccountMenu();
        Assert.assertTrue(chrome.isAccountMenuOpen(), "Account menu should open");
        Assert.assertFalse(chrome.accountDisplayName().isBlank(), "Account display name should be present");
        Assert.assertTrue(chrome.isMyProfileMenuItemVisible(), "My profile menu item should be visible");
    }

    private org.openqa.selenium.WebDriver driver() {
        return com.coldassurance.driver.DriverManager.getDriver();
    }
}
