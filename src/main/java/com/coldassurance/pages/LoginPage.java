package com.coldassurance.pages;

import com.coldassurance.utils.WaitUtils;
import org.openqa.selenium.By;

/**
 * Landing page and gateway sign-in entry points.
 * <p>
 * Locators inspected from https://coldchain-qa.kadellabs.com/ (unauthenticated).
 * Authentication is gateway-based — there is no in-app username/password form.
 * Completing sign-in requires an approved IdP / session flow (see AuthSession).
 */
public class LoginPage extends BasePage {

    // Landing page — inspected DOM
    private static final By BRAND_LINK = By.cssSelector("a.lp-brand");
    private static final By LANDING_SIGN_IN = By.cssSelector("button.lp-landing-signin");
    private static final By HERO_HEADING = By.xpath(
            "//h1[contains(.,'Know where your cold chain')]");
    private static final By SESSION_CHECK = By.xpath(
            "//*[contains(normalize-space(.),'Checking signed-in session')]");

    // Auth modal — inspected DOM
    private static final By AUTH_MODAL_ROOT = By.cssSelector("div.auth-modal-root");
    private static final By AUTH_MODAL_DIALOG = By.cssSelector("div.auth-modal-panel[role='dialog']");
    private static final By AUTH_MODAL_HEADING = By.cssSelector("div.auth-modal-panel h2");
    private static final By AUTH_GATEWAY_SIGN_IN = By.cssSelector("button.auth-sign-in");
    private static final By AUTH_FOOTNOTE = By.cssSelector("p.auth-footnote");
    private static final By CLOSE_SIGN_IN = By.cssSelector(
            "button.auth-modal-close[aria-label='Close sign in'], button.auth-modal-close");
    private static final By DISMISS_BACKDROP = By.cssSelector(
            "button.auth-modal-backdrop[aria-label='Dismiss sign in']");

    public LoginPage open() {
        openBaseUrl();
        return this;
    }

    public boolean isLandingPageLoaded() {
        WaitUtils.titleContains("Cold Assurance");
        return isDisplayed(BRAND_LINK) && isDisplayed(LANDING_SIGN_IN);
    }

    public boolean isSignInEntryPointVisible() {
        return isDisplayed(LANDING_SIGN_IN);
    }

    public String heroHeadingText() {
        return textOf(HERO_HEADING);
    }

    public LoginPage openSignInModal() {
        click(LANDING_SIGN_IN);
        WaitUtils.visible(AUTH_MODAL_DIALOG);
        return this;
    }

    public boolean isAuthModalDisplayed() {
        return isDisplayed(AUTH_MODAL_DIALOG) || isDisplayed(AUTH_MODAL_ROOT);
    }

    public String authModalHeading() {
        return textOf(AUTH_MODAL_HEADING);
    }

    public boolean isGatewaySignInCtaVisible() {
        return isDisplayed(AUTH_GATEWAY_SIGN_IN);
    }

    public String authFootnoteText() {
        return textOf(AUTH_FOOTNOTE);
    }

    public boolean footnoteMentionsGateway() {
        String footnote = authFootnoteText().toLowerCase();
        return footnote.contains("gateway") || footnote.contains("organization account");
    }

    /**
     * Clicks the gateway Sign in CTA. Completing authentication requires external IdP
     * configuration and is intentionally not automated here.
     */
    public void initiateGatewaySignIn() {
        log.info("Initiating gateway sign-in (IdP hand-off expected)");
        click(AUTH_GATEWAY_SIGN_IN);
    }

    public LoginPage closeSignInModal() {
        if (isDisplayed(CLOSE_SIGN_IN)) {
            try {
                click(CLOSE_SIGN_IN);
            } catch (Exception ex) {
                org.openqa.selenium.WebElement close = findVisible(CLOSE_SIGN_IN);
                ((org.openqa.selenium.JavascriptExecutor) driver())
                        .executeScript("arguments[0].click();", close);
            }
            WaitUtils.invisible(AUTH_MODAL_DIALOG);
            return this;
        }
        if (isDisplayed(DISMISS_BACKDROP)) {
            org.openqa.selenium.WebElement backdrop = findVisible(DISMISS_BACKDROP);
            ((org.openqa.selenium.JavascriptExecutor) driver())
                    .executeScript("arguments[0].click();", backdrop);
            WaitUtils.invisible(AUTH_MODAL_DIALOG);
        }
        return this;
    }

    public boolean isSessionCheckVisible() {
        return !driver().findElements(SESSION_CHECK).isEmpty()
                && driver().findElements(SESSION_CHECK).stream().anyMatch(e -> {
            try {
                return e.isDisplayed();
            } catch (Exception ex) {
                return false;
            }
        });
    }

    public boolean isAuthModalClosed() {
        return !isAuthModalDisplayed();
    }

    public boolean isRequestDemoVisible() {
        return isDisplayed(By.cssSelector("button.lp-btn.lp-navcta, button.lp-btn"));
    }

    public boolean isExploreReadingsVisible() {
        return isDisplayed(By.linkText("Explore the readings"))
                || isDisplayed(By.partialLinkText("Explore the readings"));
    }
}
