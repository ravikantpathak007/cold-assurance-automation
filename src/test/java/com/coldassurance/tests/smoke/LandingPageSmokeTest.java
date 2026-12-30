package com.coldassurance.tests.smoke;

import com.coldassurance.config.TestRole;
import com.coldassurance.pages.GatewayLoginFlow;
import com.coldassurance.pages.LoginPage;
import com.coldassurance.tests.base.BaseUiTest;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Landing page and authenticated session smoke checks.
 */
@Epic("UI Smoke")
@Feature("Landing & Sign-in entry")
public class LandingPageSmokeTest extends BaseUiTest {

    @Test(groups = {"bvt", "regression", "smoke", "ui"},
            description = "Verify the Cold Assurance landing page loads with the expected brand and hero content")
    @Story("QA landing page loads")
    @Severity(SeverityLevel.BLOCKER)
    @Description("Opens the QA URL and verifies the Cold Assurance landing page shell.")
    public void qaLandingPageLoads() {
        LoginPage loginPage = new LoginPage().open();

        Assert.assertTrue(loginPage.isLandingPageLoaded(),
                "Landing page did not load — brand and Sign in entry should be visible");
        Assert.assertTrue(loginPage.pageTitle().contains("Cold Assurance"),
                "Unexpected page title: " + loginPage.pageTitle());
        Assert.assertTrue(loginPage.heroHeadingText().toLowerCase().contains("cold chain"),
                "Hero heading missing expected copy. Actual: " + loginPage.heroHeadingText());

        log.info("Landing page OK | title={} url={}", loginPage.pageTitle(), loginPage.currentUrl());
    }

    @Test(groups = {"bvt", "regression", "smoke", "ui"},
            description = "Verify the sign-in page loads with the configured authentication option")
    @Story("Sign in entry point is displayed")
    @Severity(SeverityLevel.BLOCKER)
    @Description("Verifies the landing Sign in control and gateway auth modal.")
    public void signInEntryPointIsDisplayed() {
        LoginPage loginPage = new LoginPage().open();

        Assert.assertTrue(loginPage.isSignInEntryPointVisible(),
                "Landing Sign in button (button.lp-landing-signin) not visible");

        loginPage.openSignInModal();

        Assert.assertTrue(loginPage.isAuthModalDisplayed(),
                "Auth modal (div.auth-modal-panel) did not open after clicking Sign in");
        Assert.assertEquals(loginPage.authModalHeading(), "Sign in",
                "Auth modal heading mismatch");
        Assert.assertTrue(loginPage.isGatewaySignInCtaVisible(),
                "Gateway Sign in CTA (button.auth-sign-in) not visible");
        Assert.assertTrue(loginPage.footnoteMentionsGateway(),
                "Auth footnote should describe gateway/organization account authentication. Actual: "
                        + loginPage.authFootnoteText());

        log.info("Sign-in entry OK | footnote={}", loginPage.authFootnoteText());
    }

    @Test(groups = {"bvt", "regression", "smoke", "ui"},
            description = "Verify an authenticated user session is recognised after Cognito sign-in")
    @Story("Authenticated session recognition")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Signs in as Production Head via Cognito and verifies the authenticated workspace shell.")
    public void authenticatedUserSessionIsRecognised() {
        requireAuthenticatedSession(TestRole.PRODUCTION_HEAD);

        GatewayLoginFlow flow = new GatewayLoginFlow();
        Assert.assertTrue(flow.isAuthenticatedShellVisible(),
                "Authenticated workspace shell not visible after Cognito login. URL=" + flow.currentUrl());
        Assert.assertFalse(new LoginPage().isSignInEntryPointVisible(),
                "Landing Sign in should not remain after authenticated session");
        log.info("Authenticated session recognised | url={}", flow.currentUrl());
    }
}
