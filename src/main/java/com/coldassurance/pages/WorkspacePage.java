package com.coldassurance.pages;

import com.coldassurance.constants.FrameworkEnums.AppRoute;
import com.coldassurance.utils.WaitUtils;
import org.openqa.selenium.By;

/**
 * Shared authenticated workspace behaviours.
 * Sign-in gate locators are confirmed from the unauthenticated QA landing experience.
 */
public abstract class WorkspacePage extends BasePage {

    protected static final By AUTH_MODAL_DIALOG = By.cssSelector("div.auth-modal-panel[role='dialog']");
    protected static final By LANDING_SIGN_IN = By.cssSelector("button.lp-landing-signin");
    protected static final By CONNECTED_WORKSPACE = By.cssSelector("div.connected-workspace");
    protected static final By PLATFORM_HOME = By.cssSelector("div.platform-home");

    public abstract String expectedHashFragment();

    public abstract String moduleDisplayName();

    public boolean isAuthGateDisplayed() {
        return isDisplayed(AUTH_MODAL_DIALOG) || isDisplayed(LANDING_SIGN_IN);
    }

    public boolean isConnectedWorkspaceVisible() {
        return isDisplayed(CONNECTED_WORKSPACE);
    }

    public boolean hashMatchesExpected() {
        String hash = currentHash();
        String expected = expectedHashFragment().replaceFirst("^#", "");
        return hash.contains(expected.replaceFirst("^/", ""));
    }

    /**
     * Opens this module via hash navigation from the base URL.
     */
    public WorkspacePage openModule() {
        navigateToHash(AppRoute.asHash(expectedHashFragment()));
        return this;
    }

    /**
     * Best-effort page-ready check for authenticated sessions.
     * Subclasses refine with module-specific locators once inspected while signed in.
     */
    public boolean isModuleShellVisible() {
        return isConnectedWorkspaceVisible() || isDisplayed(By.linkText(moduleDisplayName()));
    }

    protected boolean headingVisible(String text) {
        By heading = By.xpath("//h1[contains(normalize-space(.),'" + text + "')] | "
                + "//h2[contains(normalize-space(.),'" + text + "')]");
        try {
            WaitUtils.visible(heading);
            return true;
        } catch (Exception ex) {
            return false;
        }
    }
}
