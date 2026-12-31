package com.coldassurance.pages;

import com.coldassurance.constants.FrameworkEnums.AppRoute;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

/**
 * Organisation Superadmin portal — live routes under {@code #/platform/*}.
 */
public class OrganisationAdminPage extends WorkspacePage {

    private static final By PLATFORM_HOME_HEADER =
            By.cssSelector("header.platform-home-header[aria-label='Platform home']");
    private static final By PLATFORM_HOME_ROOT = By.cssSelector("div.platform-home");
    private static final By ORG_HOME_HEADING =
            By.xpath("//h1[normalize-space()='Organisation home']");
    private static final By DASHBOARD_HEADING =
            By.xpath("//h1[normalize-space()='Dashboard'] | //h2[normalize-space()='Dashboard']");
    private static final By TENANTS_HEADING =
            By.xpath("//h1[normalize-space()='Tenants list'] | //h2[normalize-space()='Tenants list']");
    private static final By CREATE_HEADING =
            By.xpath("//h1[contains(.,'Create tenant')] | //h2[contains(.,'Create')] | //h2[contains(.,'Create customer tenant')]");
    private static final By NAV_DASHBOARD = By.linkText("Dashboard");
    private static final By NAV_TENANTS = By.linkText("Tenants list");
    private static final By NAV_CREATE = By.linkText("Create tenant");
    private static final By REFRESH = By.xpath("//button[normalize-space()='Refresh']");
    private static final By TOTAL_TENANTS =
            By.xpath("//*[contains(normalize-space(.),'TOTAL TENANTS') or contains(normalize-space(.),'Total tenants')]");
    private static final By API_NOT_AVAILABLE =
            By.xpath("//*[contains(normalize-space(.),'API not available') or contains(normalize-space(.),'Not available')]");
    private static final By TENANT_SEARCH =
            By.xpath("//input[contains(@placeholder,'Search tenants') or contains(@aria-label,'Search tenants')]");
    private static final By STATUS_FILTER =
            By.xpath("//select[contains(.,'All statuses') or contains(.,'Trial') or contains(.,'Active')]");
    private static final By VIEW_DETAILS =
            By.xpath("//button[contains(normalize-space(.),'View details') or normalize-space()='View']");
    private static final By COMPANY_NAME =
            By.xpath("//input[contains(@placeholder,'Company') or @aria-label='Company / customer name' or contains(@placeholder,'customer name')]");
    private static final By TENANT_CODE =
            By.xpath("//input[contains(@placeholder,'Tenant code') or @aria-label='Tenant code' or contains(@name,'code')]");
    private static final By CREATE_SUBMIT =
            By.xpath("//button[contains(normalize-space(.),'Create customer tenant')]");
    private static final By CREATE_CUSTOMER_TENANT =
            By.cssSelector("[aria-label='Create customer tenant']");
    private static final By CUSTOMER_TENANT_DIRECTORY =
            By.cssSelector("[aria-label='Customer tenant directory']");

    @Override
    public String expectedHashFragment() {
        return AppRoute.PLATFORM_DASHBOARD.path();
    }

    @Override
    public String moduleDisplayName() {
        return AppRoute.PLATFORM_DASHBOARD.displayName();
    }

    public OrganisationAdminPage open() {
        navigateToHash(AppRoute.PLATFORM_DASHBOARD.asHash());
        waitForApplicationShell();
        return this;
    }

    public OrganisationAdminPage openDashboard() {
        if (isDisplayed(NAV_DASHBOARD)) {
            click(NAV_DASHBOARD);
        } else {
            navigateToHash(AppRoute.PLATFORM_DASHBOARD.asHash());
        }
        waitForApplicationShell();
        return this;
    }

    public OrganisationAdminPage openTenantsList() {
        if (isDisplayed(NAV_TENANTS)) {
            click(NAV_TENANTS);
        } else {
            navigateToHash(AppRoute.PLATFORM_TENANTS.asHash());
        }
        waitForApplicationShell();
        return this;
    }

    public OrganisationAdminPage openCreateTenant() {
        if (isDisplayed(NAV_CREATE)) {
            click(NAV_CREATE);
        } else {
            navigateToHash(AppRoute.PLATFORM_CREATE.asHash());
        }
        waitForApplicationShell();
        return this;
    }

    public OrganisationAdminPage openTenantsAlias() {
        navigateToHash(AppRoute.TENANTS.asHash());
        waitForApplicationShell();
        return this;
    }

    public boolean isPlatformHomeVisible() {
        return isDisplayed(PLATFORM_HOME_ROOT)
                || isDisplayed(PLATFORM_HOME_HEADER)
                || isDisplayed(DASHBOARD_HEADING)
                || currentHash().contains("/platform/");
    }

    public boolean isOrganisationHomeHeadingVisible() {
        return isDisplayed(ORG_HOME_HEADING) || isDisplayed(DASHBOARD_HEADING);
    }

    public boolean isDashboardVisible() {
        return isDisplayed(DASHBOARD_HEADING) || currentHash().contains("platform/dashboard");
    }

    public boolean isTenantKpisVisible() {
        return isDisplayed(TOTAL_TENANTS)
                || !driver().findElements(By.xpath("//*[contains(.,'ACTIVE TENANTS') or contains(.,'Active tenants')]")).isEmpty();
    }

    public boolean hasUnavailableApiEmptyStates() {
        return !driver().findElements(API_NOT_AVAILABLE).isEmpty();
    }

    public boolean isTenantsListVisible() {
        return isDisplayed(TENANTS_HEADING)
                || isDisplayed(TENANT_SEARCH)
                || currentHash().contains("platform/tenants");
    }

    public boolean isTenantSearchVisible() {
        return isDisplayed(TENANT_SEARCH);
    }

    public OrganisationAdminPage searchTenants(String query) {
        type(TENANT_SEARCH, query);
        waitForApplicationShell();
        return this;
    }

    public boolean isStatusFilterVisible() {
        return isDisplayed(STATUS_FILTER);
    }

    public OrganisationAdminPage selectStatusContaining(String text) {
        WebElement select = findVisible(STATUS_FILTER);
        for (WebElement option : select.findElements(By.tagName("option"))) {
            if (option.getText() != null && option.getText().contains(text)) {
                option.click();
                waitForApplicationShell();
                return this;
            }
        }
        throw new IllegalStateException("No status option containing " + text);
    }

    public boolean isViewDetailsVisible() {
        return !driver().findElements(VIEW_DETAILS).isEmpty();
    }

    public boolean isCreateTenantPageVisible() {
        return isDisplayed(CREATE_HEADING)
                || isDisplayed(COMPANY_NAME)
                || isDisplayed(TENANT_CODE)
                || currentHash().contains("platform/create");
    }

    public boolean isCreateFormVisible() {
        return isDisplayed(COMPANY_NAME) || isDisplayed(TENANT_CODE) || isDisplayed(CREATE_SUBMIT);
    }

    /**
     * Enters an invalid short tenant code — does not submit.
     */
    public OrganisationAdminPage enterInvalidTenantCodeWithoutSubmitting() {
        if (isDisplayed(TENANT_CODE)) {
            type(TENANT_CODE, "x");
        }
        if (isDisplayed(COMPANY_NAME)) {
            type(COMPANY_NAME, "Automation Validation Only");
        }
        return this;
    }

    public boolean isCreateSubmitEnabled() {
        if (!isDisplayed(CREATE_SUBMIT)) {
            return false;
        }
        return findVisible(CREATE_SUBMIT).isEnabled();
    }

    public boolean isCreateCustomerTenantVisible() {
        return isDisplayed(CREATE_CUSTOMER_TENANT)
                || isDisplayed(NAV_CREATE)
                || isDisplayed(CREATE_SUBMIT);
    }

    public boolean isCustomerTenantDirectoryVisible() {
        return isDisplayed(CUSTOMER_TENANT_DIRECTORY)
                || isDisplayed(TENANTS_HEADING)
                || isDisplayed(TENANT_SEARCH);
    }

    public boolean isTenantActivationVisible() {
        return !driver().findElements(By.cssSelector("[aria-label='Tenant activation']")).isEmpty();
    }

    public boolean isIsolatedFromOperationalNav() {
        NavigationPage nav = new NavigationPage();
        boolean triageVisible = nav.isNavLinkVisible(AppRoute.TRIAGE_BOARD.displayName());
        boolean assetsVisible = nav.isNavLinkVisible(AppRoute.ASSETS.displayName());
        return (isPlatformHomeVisible() || isDashboardVisible()) && !triageVisible && !assetsVisible;
    }

    public boolean isLoaded() {
        return isPlatformHomeVisible()
                || isOrganisationHomeHeadingVisible()
                || isDashboardVisible()
                || isTenantsListVisible()
                || isCreateTenantPageVisible();
    }

    public boolean hasPlatformNav() {
        return isDisplayed(NAV_DASHBOARD) || isDisplayed(NAV_TENANTS) || isDisplayed(NAV_CREATE);
    }

    public boolean isRefreshVisible() {
        return isDisplayed(REFRESH);
    }
}
