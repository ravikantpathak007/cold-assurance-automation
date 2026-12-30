package com.coldassurance.pages;

import com.coldassurance.config.AuthSession;
import com.coldassurance.config.TestRole;
import com.coldassurance.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.time.Duration;

/**
 * End-to-end Cognito gateway login from the Cold Assurance landing page.
 */
public class GatewayLoginFlow extends BasePage {

    private static final By LANDING_SIGN_IN = By.cssSelector("button.lp-landing-signin");
    private static final By CONNECTED_WORKSPACE = By.cssSelector("div.connected-workspace");
    private static final By PLATFORM_HOME = By.cssSelector("div.platform-home");
    private static final By NAV_TRIAGE = By.linkText("Triage board");
    private static final By ORG_HOME_HEADING =
            By.xpath("//h1[normalize-space()='Organisation home']");

    public void signInAs(TestRole role) {
        AuthSession auth = AuthSession.current();
        if (!auth.hasInteractiveCredentials(role)) {
            throw new IllegalStateException(auth.skipReason());
        }
        String username = auth.requireUsername(role);
        String password = auth.requirePassword(role);

        LoginPage loginPage = new LoginPage().open();
        if (!loginPage.isSignInEntryPointVisible() && isAuthenticatedShellVisible()) {
            log.info("Already authenticated — skipping Cognito login for {}", role);
            return;
        }

        loginPage.openSignInModal();
        loginPage.initiateGatewaySignIn();

        CognitoLoginPage cognito = new CognitoLoginPage();
        WaitUtils.waitFor(Duration.ofSeconds(config.pageLoadTimeoutSeconds()))
                .until(d -> cognito.isOnCognitoHost()
                        || !d.findElements(By.cssSelector("input[name='username']")).isEmpty());
        cognito.signIn(username, password);

        waitForPostLoginLanding(role);
        log.info("Gateway login completed for role={} | url={}", role, currentUrl());
    }

    public boolean isAuthenticatedShellVisible() {
        if (isDisplayed(CONNECTED_WORKSPACE)
                || isDisplayed(PLATFORM_HOME)
                || isDisplayed(NAV_TRIAGE)
                || isDisplayed(ORG_HOME_HEADING)) {
            return true;
        }
        String url = currentUrl();
        return url != null
                && url.contains("coldchain-qa.kadellabs.com")
                && !url.contains("amazoncognito.com")
                && !isDisplayed(LANDING_SIGN_IN)
                && url.contains("#/");
    }

    private void waitForPostLoginLanding(TestRole role) {
        Duration timeout = Duration.ofSeconds(Math.max(config.pageLoadTimeoutSeconds(), 45));
        WaitUtils.waitFor(timeout).until(ExpectedConditions.or(
                ExpectedConditions.urlContains("coldchain-qa.kadellabs.com"),
                ExpectedConditions.urlContains("/auth/callback")
        ));
        WaitUtils.waitFor(timeout).until(d -> {
            String url = d.getCurrentUrl();
            return url != null
                    && url.contains("coldchain-qa.kadellabs.com")
                    && !url.contains("amazoncognito.com")
                    && !url.contains("/auth/callback");
        });
        waitForApplicationShell();

        if (role == TestRole.ORG_SUPERADMIN) {
            WaitUtils.waitFor(timeout).until(d ->
                    !d.findElements(PLATFORM_HOME).isEmpty()
                            || !d.findElements(ORG_HOME_HEADING).isEmpty()
                            || (d.getCurrentUrl() != null && d.getCurrentUrl().contains("tenant")));
        } else {
            WaitUtils.waitFor(timeout).until(d ->
                    !d.findElements(CONNECTED_WORKSPACE).isEmpty()
                            || !d.findElements(NAV_TRIAGE).isEmpty()
                            || (d.getCurrentUrl() != null && d.getCurrentUrl().contains("#/")));
        }
    }
}
