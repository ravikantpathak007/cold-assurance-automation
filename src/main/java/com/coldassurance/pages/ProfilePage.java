package com.coldassurance.pages;

import com.coldassurance.constants.FrameworkEnums.AppRoute;
import org.openqa.selenium.By;

/**
 * Authenticated My profile page — {@code #/profile}.
 */
public class ProfilePage extends WorkspacePage {

    private static final By HEADING = By.xpath(
            "//h1[contains(normalize-space(.),'profile') or contains(normalize-space(.),'Profile')] | "
                    + "//h2[contains(normalize-space(.),'profile') or contains(normalize-space(.),'Profile')]");
    private static final By MOBILE = By.cssSelector("input[placeholder*='98765'], input[placeholder*='+91']");
    private static final By DESIGNATION = By.cssSelector("input[placeholder*='Plant Manager']");
    private static final By DEPARTMENT = By.cssSelector("input[placeholder*='Operations']");
    private static final By SAVE = By.xpath("//button[normalize-space()='Save changes']");

    @Override
    public String expectedHashFragment() {
        return AppRoute.PROFILE.path();
    }

    @Override
    public String moduleDisplayName() {
        return AppRoute.PROFILE.displayName();
    }

    public ProfilePage open() {
        navigateToHash(AppRoute.PROFILE.asHash());
        waitForApplicationShell();
        return this;
    }

    public boolean isLoaded() {
        return currentHash().contains("profile")
                || isDisplayed(HEADING)
                || isDisplayed(SAVE)
                || isDisplayed(MOBILE);
    }

    public boolean hasEditableProfileFields() {
        return isDisplayed(MOBILE) || isDisplayed(DESIGNATION) || isDisplayed(DEPARTMENT);
    }

    public boolean isSaveVisible() {
        return isDisplayed(SAVE);
    }

    /**
     * Clears mobile and tabs away — does not click Save (shared QA safety).
     */
    public ProfilePage clearMobileWithoutSaving() {
        if (isDisplayed(MOBILE)) {
            type(MOBILE, "");
        }
        return this;
    }
}
