package com.coldassurance.pages;

import com.coldassurance.constants.FrameworkEnums.AppRoute;
import org.openqa.selenium.By;

/**
 * Administration module — SPA path {@code #/setup}.
 */
public class AdministrationPage extends WorkspacePage {

    private static final By HEADING = By.xpath(
            "//h2[contains(normalize-space(.),'Administration') or normalize-space()='Setup']");
    private static final By SECTION_NAV =
            By.cssSelector("nav.setup-admin-nav[aria-label='Administration sections']");
    private static final By SECTION_EMPLOYEE_BTN =
            By.xpath("//nav[contains(@class,'setup-admin-nav')]//button[contains(normalize-space(.),'Employee')]");
    private static final By SECTION_PLANT =
            By.xpath("//nav[contains(@class,'setup-admin-nav')]//button[contains(normalize-space(.),'Plant management')]");
    private static final By SECTION_SETTINGS =
            By.xpath("//nav[contains(@class,'setup-admin-nav')]//button[contains(normalize-space(.),'Operational settings')]");
    private static final By SECTION_ESTATE =
            By.xpath("//nav[contains(@class,'setup-admin-nav')]//button[contains(normalize-space(.),'Monitoring estate')]");
    private static final By EMPLOYEE_SEARCH =
            By.xpath("//input[contains(@placeholder,'Name or email') or @aria-label='Name or email']");
    private static final By ROLE_FILTER =
            By.xpath("//select[contains(.,'All roles') or contains(.,'Production Head')]");
    private static final By CREATE_EMPLOYEE =
            By.xpath("//button[contains(normalize-space(.),'Create employee')]");
    private static final By DISPLAY_NAME =
            By.xpath("//input[contains(@placeholder,\"employee's full name\") or contains(@placeholder,'full name')]");
    private static final By EMAIL =
            By.xpath("//input[contains(@placeholder,'employee@company.com') or @type='email']");
    private static final By PLANT_NAME =
            By.xpath("//input[contains(@placeholder,'Bhopal Plant') or contains(@placeholder,'Plant')]");
    private static final By SITE_CODE =
            By.xpath("//input[contains(@placeholder,'PLT-') or contains(@placeholder,'site')]");
    private static final By DIRECTORY_TABLE =
            By.cssSelector("table.tenant-team-directory__table, table.plant-directory__table, table.asset-table");

    @Override
    public String expectedHashFragment() {
        return AppRoute.ADMINISTRATION.path();
    }

    @Override
    public String moduleDisplayName() {
        return AppRoute.ADMINISTRATION.displayName();
    }

    public AdministrationPage open() {
        openModule();
        waitForApplicationShell();
        return this;
    }

    public boolean isLoaded() {
        return hashMatchesExpected()
                && (isDisplayed(HEADING)
                || isSectionNavVisible()
                || isModuleShellVisible());
    }

    public boolean isSectionNavVisible() {
        return isDisplayed(SECTION_NAV)
                || isDisplayed(SECTION_EMPLOYEE_BTN)
                || isDisplayed(SECTION_PLANT)
                || isDisplayed(SECTION_SETTINGS)
                || isDisplayed(SECTION_ESTATE);
    }

    public AdministrationPage openEmployeeSection() {
        return openSection(SECTION_EMPLOYEE_BTN);
    }

    public AdministrationPage openPlantSection() {
        return openSection(SECTION_PLANT);
    }

    public AdministrationPage openOperationalSettings() {
        return openSection(SECTION_SETTINGS);
    }

    public AdministrationPage openMonitoringEstate() {
        return openSection(SECTION_ESTATE);
    }

    private AdministrationPage openSection(By locator) {
        new WorkspaceChrome().dismissProfileBannerIfPresent();
        if (isDisplayed(locator)) {
            jsClickWithRetry(locator, 3);
            waitForApplicationShell();
        }
        return this;
    }

    public boolean isEmployeeDirectoryChromeVisible() {
        return isDisplayed(EMPLOYEE_SEARCH) || isDisplayed(ROLE_FILTER) || isDisplayed(DIRECTORY_TABLE);
    }

    public boolean isCreateEmployeeFormVisible() {
        return isDisplayed(CREATE_EMPLOYEE) || isDisplayed(DISPLAY_NAME) || isDisplayed(EMAIL);
    }

    /**
     * Leaves required name blank — does not click Create.
     */
    public AdministrationPage clearDisplayNameWithoutSubmitting() {
        if (isDisplayed(DISPLAY_NAME)) {
            type(DISPLAY_NAME, "");
        }
        return this;
    }

    public boolean isCreateEmployeeEnabled() {
        if (!isDisplayed(CREATE_EMPLOYEE)) {
            return false;
        }
        return findVisible(CREATE_EMPLOYEE).isEnabled();
    }

    public boolean isPlantFormVisible() {
        return isDisplayed(PLANT_NAME) || isDisplayed(SITE_CODE)
                || !driver().findElements(By.xpath("//*[contains(.,'Register plant') or contains(.,'Plant name')]")).isEmpty();
    }

    public boolean isPeopleCueVisible() {
        return isDisplayed(SECTION_EMPLOYEE_BTN)
                || !driver().findElements(By.xpath("//*[contains(.,'People') or contains(.,'Employee')]")).isEmpty();
    }

    public boolean isPlantCueVisible() {
        return isDisplayed(SECTION_PLANT)
                || !driver().findElements(By.xpath("//*[contains(.,'Plant')]")).isEmpty();
    }

    public boolean isPoliciesCueVisible() {
        return isDisplayed(SECTION_SETTINGS)
                || !driver().findElements(By.xpath("//*[contains(.,'Policy') or contains(.,'Operational settings')]")).isEmpty();
    }

    public boolean isEstateCueVisible() {
        return isDisplayed(SECTION_ESTATE)
                || !driver().findElements(By.xpath("//*[contains(.,'Estate') or contains(.,'Monitoring estate')]")).isEmpty();
    }

    public boolean isDirectoryTableVisible() {
        return isDisplayed(DIRECTORY_TABLE);
    }
}
