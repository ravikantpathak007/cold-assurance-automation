package com.coldassurance.pages;

import com.coldassurance.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;

import java.time.Duration;

/**
 * Authenticated workspace chrome: brand, global search, account menu, sign-out.
 * Locators confirmed from the QA SPA bundle ({@code tnt-*} classes).
 */
public class WorkspaceChrome extends BasePage {

    private static final By HEADER = By.cssSelector("header.tnt-header, .tnt-header");
    private static final By BRAND = By.cssSelector(".tnt-brand, .tnt-brand-name, .tnt-brand-product");
    private static final By GLOBAL_SEARCH_FORM = By.cssSelector("form.tnt-search[role='search']");
    private static final By GLOBAL_SEARCH_INPUT =
            By.cssSelector("form.tnt-search input[type='search'][aria-label='Find asset, incident or alarm']");
    private static final By ACCOUNT_AVATAR =
            By.cssSelector("button.tnt-avatar[aria-haspopup='menu'], button.tnt-avatar");
    private static final By ACCOUNT_MENU = By.cssSelector("div.tnt-account-menu[role='menu'], div.tnt-account-menu");
    private static final By ACCOUNT_NAME = By.cssSelector(".tnt-account-menu-name");
    private static final By ACCOUNT_ROLE = By.cssSelector(".tnt-account-menu-role");
    private static final By MENU_MY_PROFILE =
            By.xpath("//div[contains(@class,'tnt-account-menu')]//button[@role='menuitem'][normalize-space()='My profile']");
    private static final By MENU_SIGN_OUT =
            By.xpath("//div[contains(@class,'tnt-account-menu')]//button[@role='menuitem'][normalize-space()='Sign out']");
    private static final By LANDING_SIGN_IN = By.cssSelector("button.lp-landing-signin");
    private static final By FACILITY_FILTER =
            By.cssSelector("button.tnt-chip[aria-label='Facility / fleet']");
    private static final By PERIOD_FILTER =
            By.cssSelector("button.tnt-chip[aria-label='Period']");
    /** Prefer trigger; fallback is CSS-hidden once the portal host mounts. */
    private static final By NOTIFICATIONS_TRIGGER = By.cssSelector("button.notifications-trigger");
    private static final By NOTIFICATIONS_FALLBACK = By.cssSelector("button.tnt-bell-fallback");
    private static final By NOTIFICATIONS_PANEL =
            By.cssSelector(".notifications-panel[role='dialog'], .notifications-panel");
    private static final By FILTER_MENU =
            By.cssSelector("[role='menu'], [role='listbox'], ul.tnt-filter-menu, .tnt-filter-menu");

    public boolean isWorkspaceChromeVisible() {
        return isDisplayed(ACCOUNT_AVATAR) || isDisplayed(HEADER) || isDisplayed(BRAND);
    }

    public boolean isGlobalSearchVisible() {
        return isDisplayed(GLOBAL_SEARCH_FORM) || isDisplayed(GLOBAL_SEARCH_INPUT);
    }

    public WorkspaceChrome search(String query) {
        WebElement input = findVisible(GLOBAL_SEARCH_INPUT);
        input.clear();
        input.sendKeys(query);
        input.sendKeys(Keys.ENTER);
        waitForApplicationShell();
        return this;
    }

    public WorkspaceChrome dismissProfileBannerIfPresent() {
        By remindLater = By.xpath(
                "//button[normalize-space()='Remind me later'] | //button[contains(.,'Remind me later')]");
        try {
            if (!driver().findElements(remindLater).isEmpty()) {
                WebElement button = driver().findElements(remindLater).get(0);
                if (button.isDisplayed()) {
                    try {
                        button.click();
                    } catch (Exception ex) {
                        ((JavascriptExecutor) driver()).executeScript("arguments[0].click();", button);
                    }
                }
            }
        } catch (Exception ignored) {
            // banner is optional
        }
        return this;
    }

    public WorkspaceChrome openAccountMenu() {
        dismissProfileBannerIfPresent();
        if (isAccountMenuOpen()) {
            return this;
        }
        WebElement avatar = findClickable(ACCOUNT_AVATAR);
        try {
            avatar.click();
        } catch (Exception ex) {
            ((JavascriptExecutor) driver()).executeScript("arguments[0].click();", avatar);
        }
        try {
            WaitUtils.waitFor(Duration.ofSeconds(5)).until(d -> isAccountMenuOpen()
                    || "true".equalsIgnoreCase(avatar.getAttribute("aria-expanded")));
        } catch (Exception ignored) {
            // retry with JS click
            ((JavascriptExecutor) driver()).executeScript("arguments[0].click();", avatar);
        }
        WaitUtils.visible(ACCOUNT_MENU);
        return this;
    }

    public boolean isAccountMenuOpen() {
        try {
            return !driver().findElements(ACCOUNT_MENU).isEmpty()
                    && driver().findElements(ACCOUNT_MENU).stream().anyMatch(WebElement::isDisplayed);
        } catch (Exception ex) {
            return false;
        }
    }

    public String accountDisplayName() {
        openAccountMenu();
        return textOf(ACCOUNT_NAME);
    }

    public String accountRoleLabel() {
        if (!isAccountMenuOpen()) {
            openAccountMenu();
        }
        return textOf(ACCOUNT_ROLE);
    }

    public boolean isMyProfileMenuItemVisible() {
        if (!isAccountMenuOpen()) {
            openAccountMenu();
        }
        return isDisplayed(MENU_MY_PROFILE);
    }

    public WorkspaceChrome openMyProfile() {
        if (!isAccountMenuOpen()) {
            openAccountMenu();
        }
        click(MENU_MY_PROFILE);
        waitForApplicationShell();
        return this;
    }

    /**
     * Signs out via the account menu (SPA calls {@code POST /auth/logout}).
     */
    public LoginPage signOut() {
        if (!isAccountMenuOpen()) {
            openAccountMenu();
        }
        WebElement signOut = findClickable(MENU_SIGN_OUT);
        try {
            signOut.click();
        } catch (Exception ex) {
            ((JavascriptExecutor) driver()).executeScript("arguments[0].click();", signOut);
        }
        WaitUtils.waitFor(Duration.ofSeconds(Math.max(config.explicitWaitSeconds(), 25)))
                .until(d -> !d.findElements(LANDING_SIGN_IN).isEmpty()
                        || (d.getCurrentUrl() != null
                        && d.getCurrentUrl().contains("coldchain-qa")
                        && !d.getCurrentUrl().contains("#/")));
        waitForApplicationShell();
        return new LoginPage();
    }

    public boolean isSignedOut() {
        return isDisplayed(LANDING_SIGN_IN);
    }

    public boolean isFacilityFilterVisible() {
        return isDisplayed(FACILITY_FILTER);
    }

    public boolean isFacilityFilterDisabled() {
        if (!isFacilityFilterVisible()) {
            return false;
        }
        WebElement button = findVisible(FACILITY_FILTER);
        return !button.isEnabled()
                || "true".equalsIgnoreCase(button.getAttribute("disabled"))
                || "true".equalsIgnoreCase(button.getAttribute("aria-disabled"));
    }

    public WorkspaceChrome openFacilityFilter() {
        dismissProfileBannerIfPresent();
        click(FACILITY_FILTER);
        return this;
    }

    public boolean isFilterMenuOpen() {
        return !driver().findElements(FILTER_MENU).isEmpty()
                && driver().findElements(FILTER_MENU).stream().anyMatch(WebElement::isDisplayed);
    }

    public WorkspaceChrome selectFacilityOptionContaining(String text) {
        openFacilityFilter();
        By option = By.xpath(
                "//ul[contains(@class,'tnt-filter-menu')]//li[contains(normalize-space(.),'" + text + "')]"
                        + " | //*[@role='option' or @role='menuitem'][contains(normalize-space(.),'" + text + "')]");
        if (!driver().findElements(option).isEmpty()) {
            jsClick(option);
            waitForApplicationShell();
        }
        return this;
    }

    public boolean isPeriodFilterVisible() {
        return isDisplayed(PERIOD_FILTER);
    }

    public WorkspaceChrome openPeriodFilter() {
        dismissProfileBannerIfPresent();
        click(PERIOD_FILTER);
        return this;
    }

    public WorkspaceChrome selectPeriodOptionContaining(String text) {
        openPeriodFilter();
        By option = By.xpath(
                "//ul[contains(@class,'tnt-filter-menu')]//li[contains(normalize-space(.),'" + text + "')]"
                        + " | //*[@role='option' or @role='menuitem'][contains(normalize-space(.),'" + text + "')]");
        if (!driver().findElements(option).isEmpty()) {
            jsClick(option);
            waitForApplicationShell();
        }
        return this;
    }

    public boolean isNotificationsVisible() {
        return isDisplayed(NOTIFICATIONS_TRIGGER) || isDisplayed(NOTIFICATIONS_FALLBACK);
    }

    private By activeNotificationsButton() {
        if (isDisplayed(NOTIFICATIONS_TRIGGER)) {
            return NOTIFICATIONS_TRIGGER;
        }
        return NOTIFICATIONS_FALLBACK;
    }

    public WorkspaceChrome openNotifications() {
        dismissProfileBannerIfPresent();
        jsClick(activeNotificationsButton());
        return this;
    }

    public boolean isNotificationsExpanded() {
        if (!isNotificationsVisible()) {
            return false;
        }
        By buttonLocator = activeNotificationsButton();
        WebElement button = findVisible(buttonLocator);
        return "true".equalsIgnoreCase(button.getAttribute("aria-expanded"))
                || isDisplayed(NOTIFICATIONS_PANEL)
                || isFilterMenuOpen()
                || !driver().findElements(By.cssSelector("[role='menu'], [role='dialog']")).isEmpty();
    }
}
