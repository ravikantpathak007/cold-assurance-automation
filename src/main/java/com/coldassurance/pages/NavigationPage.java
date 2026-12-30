package com.coldassurance.pages;

import com.coldassurance.config.AppRoutes;
import org.openqa.selenium.By;

/**
 * Operational module navigation for the authenticated workspace shell.
 * Route paths confirmed from the QA SPA navigation arrays ({@code uR}, {@code dR}).
 * <p>
 * Sidebar link locators use accessible names from those arrays. Full verification
 * of authenticated shell elements requires an approved session.
 */
public class NavigationPage extends BasePage {

    private static final By NAV_TRIAGE = By.linkText(AppRoutes.NAME_TRIAGE);
    private static final By NAV_ASSETS = By.linkText(AppRoutes.NAME_ASSETS);
    private static final By NAV_ALARMS = By.linkText(AppRoutes.NAME_ALARMS);
    private static final By NAV_INCIDENTS_QA = By.linkText(AppRoutes.NAME_INCIDENTS_QA);
    private static final By NAV_HISTORY = By.linkText(AppRoutes.NAME_HISTORY);
    private static final By NAV_REPORTS = By.linkText(AppRoutes.NAME_REPORTS);
    private static final By NAV_MAINTENANCE = By.linkText(AppRoutes.NAME_MAINTENANCE);
    private static final By NAV_MAP = By.linkText(AppRoutes.NAME_MAP);
    private static final By NAV_ADMINISTRATION = By.linkText(AppRoutes.NAME_ADMINISTRATION);

    public TriageBoardPage openTriageBoard() {
        navigateToHash(AppRoutes.asHash(AppRoutes.TRIAGE_BOARD));
        return new TriageBoardPage();
    }

    public AssetsPage openAssets() {
        navigateToHash(AppRoutes.asHash(AppRoutes.ASSETS));
        return new AssetsPage();
    }

    public AlarmsPage openAlarms() {
        navigateToHash(AppRoutes.asHash(AppRoutes.ALARMS));
        return new AlarmsPage();
    }

    public IncidentsAndQAPage openIncidentsAndQA() {
        navigateToHash(AppRoutes.asHash(AppRoutes.INCIDENTS_AND_QA));
        return new IncidentsAndQAPage();
    }

    public HistoryPage openHistory() {
        navigateToHash(AppRoutes.asHash(AppRoutes.HISTORY));
        return new HistoryPage();
    }

    public ReportsPage openReports() {
        navigateToHash(AppRoutes.asHash(AppRoutes.REPORTS));
        return new ReportsPage();
    }

    public MaintenancePage openMaintenance() {
        navigateToHash(AppRoutes.asHash(AppRoutes.MAINTENANCE));
        return new MaintenancePage();
    }

    public MapPage openMap() {
        navigateToHash(AppRoutes.asHash(AppRoutes.MAP));
        return new MapPage();
    }

    public AdministrationPage openAdministration() {
        navigateToHash(AppRoutes.asHash(AppRoutes.ADMINISTRATION));
        return new AdministrationPage();
    }

    public OrganisationAdminPage openTenantPreview() {
        navigateToHash(AppRoutes.asHash(AppRoutes.TENANT_PREVIEW));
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
