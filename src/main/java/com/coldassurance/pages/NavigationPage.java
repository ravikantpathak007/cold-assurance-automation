package com.coldassurance.pages;

import com.coldassurance.constants.FrameworkEnums.AppRoute;
import org.openqa.selenium.By;

/**
 * Operational module navigation for the authenticated workspace shell.
 * Route paths confirmed from the QA SPA navigation arrays ({@code uR}, {@code dR}).
 * <p>
 * Sidebar link locators use accessible names from those arrays. Full verification
 * of authenticated shell elements requires an approved session.
 */
public class NavigationPage extends BasePage {

    private static final By NAV_TRIAGE = By.linkText(AppRoute.TRIAGE_BOARD.displayName());
    private static final By NAV_ASSETS = By.linkText(AppRoute.ASSETS.displayName());
    private static final By NAV_ALARMS = By.linkText(AppRoute.ALARMS.displayName());
    private static final By NAV_INCIDENTS_QA = By.linkText(AppRoute.INCIDENTS_AND_QA.displayName());
    private static final By NAV_HISTORY = By.linkText(AppRoute.HISTORY.displayName());
    private static final By NAV_REPORTS = By.linkText(AppRoute.REPORTS.displayName());
    private static final By NAV_MAINTENANCE = By.linkText(AppRoute.MAINTENANCE.displayName());
    private static final By NAV_MAP = By.linkText(AppRoute.MAP.displayName());
    private static final By NAV_ADMINISTRATION = By.linkText(AppRoute.ADMINISTRATION.displayName());

    public TriageBoardPage openTriageBoard() {
        navigateToHash(AppRoute.TRIAGE_BOARD.asHash());
        return new TriageBoardPage();
    }

    public AssetsPage openAssets() {
        navigateToHash(AppRoute.ASSETS.asHash());
        return new AssetsPage();
    }

    public AlarmsPage openAlarms() {
        navigateToHash(AppRoute.ALARMS.asHash());
        return new AlarmsPage();
    }

    public IncidentsAndQAPage openIncidentsAndQA() {
        navigateToHash(AppRoute.INCIDENTS_AND_QA.asHash());
        return new IncidentsAndQAPage();
    }

    public HistoryPage openHistory() {
        navigateToHash(AppRoute.HISTORY.asHash());
        return new HistoryPage();
    }

    public ReportsPage openReports() {
        navigateToHash(AppRoute.REPORTS.asHash());
        return new ReportsPage();
    }

    public MaintenancePage openMaintenance() {
        navigateToHash(AppRoute.MAINTENANCE.asHash());
        return new MaintenancePage();
    }

    public MapPage openMap() {
        navigateToHash(AppRoute.MAP.asHash());
        return new MapPage();
    }

    public AdministrationPage openAdministration() {
        navigateToHash(AppRoute.ADMINISTRATION.asHash());
        return new AdministrationPage();
    }

    public OrganisationAdminPage openTenantPreview() {
        navigateToHash(AppRoute.TENANT_PREVIEW.asHash());
        return new OrganisationAdminPage();
    }

    public boolean isOperationalNavVisible() {
        return isDisplayed(NAV_TRIAGE)
                && isDisplayed(NAV_ASSETS)
                && isDisplayed(NAV_ALARMS);
    }

    public boolean isNavLinkVisible(String linkText) {
        return isDisplayed(By.linkText(linkText));
    }

    public void clickNav(String linkText) {
        click(By.linkText(linkText));
        waitForApplicationShell();
    }
}
