package com.coldassurance.pages.inventory;

import org.openqa.selenium.By;

import java.util.List;

import static com.coldassurance.pages.inventory.UiElementSpec.optional;
import static com.coldassurance.pages.inventory.UiElementSpec.required;

/**
 * Live-confirmed UI element catalogs per page (aria-labels / labels from QA SPA bundle).
 * Required = always expected for Production Head / Org Superadmin on that page.
 * Optional = data-dependent, role-gated, or empty-state alternate.
 */
public final class PageElementCatalogs {

    private PageElementCatalogs() {
    }

    private static By aria(String label) {
        return By.cssSelector("[aria-label='" + label + "']");
    }

    private static By buttonText(String text) {
        return By.xpath("//button[normalize-space()='" + text + "' or contains(normalize-space(.),'" + text + "')]");
    }

    private static By heading(String text) {
        return By.xpath("//h1[normalize-space()='" + text + "'] | //h2[normalize-space()='" + text + "'] | //h3[normalize-space()='" + text + "']");
    }

    public static List<UiElementSpec> workspaceChromeProductionHead() {
        return List.of(
                required("Application header", aria("Application header"), By.cssSelector("header.tnt-header")),
                required("Brand", By.cssSelector(".tnt-brand, .tnt-brand-name")),
                required("Main navigation", aria("Main navigation"), By.cssSelector("nav.tnt-nav, nav[aria-label='Main navigation']")),
                required("Global search", aria("Find asset, incident or alarm"), By.cssSelector("form.tnt-search")),
                required("Facility / fleet filter", aria("Facility / fleet")),
                required("Period filter", aria("Period")),
                required("Notifications", By.cssSelector("button.notifications-trigger"), By.cssSelector("button.tnt-bell-fallback")),
                required("Account avatar", By.cssSelector("button.tnt-avatar")),
                required("Nav Triage board", By.linkText("Triage board")),
                required("Nav Assets", By.linkText("Assets")),
                required("Nav Alarms", By.linkText("Alarms")),
                required("Nav Incidents & QA", By.linkText("Incidents & QA")),
                required("Nav History", By.linkText("History")),
                required("Nav Reports", By.linkText("Reports")),
                required("Nav Maintenance", By.linkText("Maintenance")),
                required("Nav Map", By.linkText("Map")),
                required("Nav Administration", By.linkText("Administration")),
                optional("Profile completion banner", aria("Complete your profile"),
                        By.xpath("//*[contains(normalize-space(.),'Complete your profile') or contains(normalize-space(.),'Remind me later')]"))
        );
    }

    public static List<UiElementSpec> accountMenuOpened() {
        return List.of(
                required("Account menu", By.cssSelector("div.tnt-account-menu[role='menu']")),
                required("Account display name", By.cssSelector(".tnt-account-menu-name")),
                required("Account role", By.cssSelector(".tnt-account-menu-role")),
                required("My profile menu item",
                        By.xpath("//div[contains(@class,'tnt-account-menu')]//button[@role='menuitem'][normalize-space()='My profile']")),
                required("Sign out menu item",
                        By.xpath("//div[contains(@class,'tnt-account-menu')]//button[@role='menuitem'][normalize-space()='Sign out']"))
        );
    }

    public static List<UiElementSpec> profilePage() {
        return List.of(
                required("Profile heading", heading("My profile"), heading("Profile"),
                        By.xpath("//h1[contains(.,'profile') or contains(.,'Profile')] | //h2[contains(.,'profile') or contains(.,'Profile')]")),
                required("Save changes or Saving state",
                        buttonText("Save changes"),
                        By.xpath("//button[contains(normalize-space(.),'Saving') or @type='submit']")),
                optional("Mobile field", By.cssSelector("input[placeholder*='98765'], input[placeholder*='+91'], input[aria-label*='Mobile']")),
                optional("Designation field", By.cssSelector("input[placeholder*='Plant Manager'], input[aria-label*='Designation']")),
                optional("Department field", By.cssSelector("input[placeholder*='Operations'], input[aria-label*='Department']")),
                optional("Email field", By.cssSelector("input[type='email']")),
                optional("Cancel", buttonText("Cancel"))
        );
    }

    public static List<UiElementSpec> triageBoard() {
        return List.of(
                required("Triage board region", aria("Triage board"), By.cssSelector("section.triage-board")),
                required("Triage heading", heading("Triage board")),
                required("Refresh data", aria("Refresh data"), buttonText("Refresh data")),
                required("Snapshot / status chip", By.cssSelector(".triage-snapshot-chip"), By.cssSelector("[role='status']")),
                required("Summary meta", By.cssSelector(".triage-summary-meta")),
                required("Kanban columns", By.cssSelector("div.triage-columns")),
                required("Column Needs acknowledgement",
                        By.xpath("//div[contains(@class,'triage-column')]//h3[normalize-space()='Needs acknowledgement']")),
                required("Column Acknowledged · investigating",
                        By.xpath("//div[contains(@class,'triage-column')]//h3[contains(.,'investigating')]")),
                required("Column Recovered · awaiting review",
                        By.xpath("//div[contains(@class,'triage-column')]//h3[contains(.,'awaiting review')]")),
                required("Column Monitoring unavailable",
                        By.xpath("//div[contains(@class,'triage-column')]//h3[normalize-space()='Monitoring unavailable']")),
                required("Column Within limit",
                        By.xpath("//div[contains(@class,'triage-column')]//h3[normalize-space()='Within limit']")),
                optional("Triage cards", By.cssSelector("div.triage-card")),
                optional("Open details", buttonText("Open details")),
                optional("Empty state", By.cssSelector(".triage-empty"))
        );
    }

    public static List<UiElementSpec> assets() {
        return List.of(
                required("Assets heading", heading("Assets"), aria("Assets")),
                required("Asset inventory table or empty",
                        aria("Asset inventory table"), By.cssSelector("table.asset-table"), By.cssSelector(".asset-empty")),
                required("Toolbar / filters", By.cssSelector(".asset-toolbar"), By.cssSelector(".asset-filters")),
                required("Label search",
                        By.cssSelector("input[placeholder*='Asset'], input[placeholder*='storage-area'], input[aria-label*='Asset']")),
                required("Location filter",
                        By.xpath("//select[contains(.,'All locations') or contains(.,'Bhopal') or contains(.,'Indore') or contains(.,'QA Demo')]")),
                required("Show filter",
                        By.xpath("//select[contains(.,'All assets') or contains(.,'Needs attention') or contains(.,'Monitoring gaps')]")),
                optional("Asset pages pagination", aria("Asset pages"), By.cssSelector(".asset-pagination")),
                optional("Results summary", By.cssSelector(".asset-results")),
                optional("Refresh data", aria("Refresh data"), buttonText("Refresh data")),
                optional("Inspect asset", buttonText("Inspect")),
                optional("Asset rows", By.cssSelector("table.asset-table tbody tr")),
                optional("Quick view", By.cssSelector(".asset-quick-view")),
                optional("Device diagnostics", By.xpath("//*[contains(normalize-space(.),'Device diagnostics')]")),
                optional("Lede", By.cssSelector(".asset-explorer-lede"))
        );
    }

    public static List<UiElementSpec> alarms() {
        return List.of(
                required("Alarms heading", heading("Alarms")),
                required("Page meta / policy cue",
                        By.xpath("//*[contains(normalize-space(.),'policy settings') or contains(normalize-space(.),'Alert settings')]")),
                required("Active alerts", aria("Active alerts and incidents"),
                        By.xpath("//summary[normalize-space()='Active alerts'] | //*[contains(normalize-space(.),'Active alerts')]")),
                // Policy / WhatsApp / rooms render after alert-settings finishes loading
                optional("Alert settings section", aria("Alert settings"), heading("Alert settings")),
                optional("Default alert policy", aria("Default alert policy"), heading("Default alert policy")),
                optional("Temperature threshold", aria("Temperature threshold"),
                        By.xpath("//*[contains(normalize-space(.),'Temperature threshold')]")),
                optional("Save default policy (visible, do not click)", buttonText("Save default policy")),
                optional("WhatsApp notifications", aria("WhatsApp notifications"),
                        By.xpath("//*[contains(normalize-space(.),'WhatsApp')]")),
                optional("WhatsApp coverage", aria("WhatsApp coverage")),
                optional("Cold-storage rooms", aria("Cold-storage rooms"),
                        By.xpath("//*[contains(normalize-space(.),'Cold-storage rooms') or contains(normalize-space(.),'Cold storage')]")),
                optional("Search rooms", aria("Search rooms"),
                        By.cssSelector("input[placeholder*='Search rooms'], input[aria-label='Search rooms']")),
                optional("Filter rooms", aria("Filter rooms"),
                        By.xpath("//select[contains(.,'All rooms') or contains(.,'Temperature') or @aria-label='Filter rooms']")),
                optional("Cold Storage Cases", aria("Cold Storage Cases"), heading("Cold Storage Cases")),
                optional("Filter cases by state", aria("Filter cases by state"),
                        By.xpath("//select[contains(.,'All states') or contains(.,'investigating') or @aria-label='Filter cases by state']")),
                optional("Alert overview", aria("Alert overview")),
                optional("Alert analytics", aria("Alert analytics")),
                optional("Alert distribution", aria("Alert distribution")),
                optional("Unacknowledged only", By.xpath("//*[contains(normalize-space(.),'Unacknowledged only')]")),
                optional("Refresh settings", buttonText("Refresh settings")),
                optional("Save & apply (visible, do not click)", buttonText("Save & apply")),
                optional("Save WhatsApp (visible, do not click)", buttonText("Save WhatsApp")),
                optional("Case pages", aria("Case pages")),
                optional("Cold storage cases table", aria("Cold storage cases table"))
        );
    }

    public static List<UiElementSpec> incidentsAndQa() {
        return List.of(
                required("Incidents & QA heading", heading("Incidents & QA")),
                required("Monitoring status", aria("Monitoring status")),
                optional("Coverage and QA outcomes", heading("Coverage and QA outcomes")),
                optional("QA outcomes", aria("QA outcomes")),
                optional("Recorded QA disposition", aria("Recorded QA disposition")),
                optional("Incident progress", aria("Incident progress")),
                optional("Retry", buttonText("Retry"))
        );
    }

    public static List<UiElementSpec> history() {
        return List.of(
                required("History heading", heading("History")),
                required("History page meta",
                        By.xpath("//*[contains(normalize-space(.),'Telemetry trends') or contains(normalize-space(.),'Alert and trend')]")),
                optional("Asset / monitor", aria("Asset / monitor"),
                        By.cssSelector(".insights-asset-selector, .insights-asset-field"),
                        By.xpath("//select[contains(.,'Asset') or @aria-label='Asset / monitor']")),
                optional("Reporting period", aria("Reporting period"),
                        By.xpath("//*[contains(normalize-space(.),'Reporting period')]"),
                        By.xpath("//select[contains(.,'day') or contains(.,'7') or contains(.,'30') or @aria-label='Reporting period']")),
                optional("Compare by / history channel", aria("History channel"),
                        By.xpath("//select[contains(.,'Site') or contains(.,'Asset class') or contains(.,'Device model')]"),
                        By.xpath("//*[contains(normalize-space(.),'Compare by')]")),
                optional("History navigation", aria("History navigation")),
                optional("History range", aria("History range")),
                optional("Chart series", aria("Chart series"),
                        By.cssSelector(".dashboard-chart, .insights-chart, [aria-label='Chart series']")),
                optional("Zoom in history", aria("Zoom in history")),
                optional("Zoom out history", aria("Zoom out history")),
                optional("Earlier period", aria("Earlier period")),
                optional("Later period", aria("Later period")),
                optional("Open Reports link", By.xpath("//a[contains(normalize-space(.),'Open Reports')]")),
                optional("Refresh data", aria("Refresh data"), buttonText("Refresh")),
                optional("Asset trend", aria("Asset trend")),
                optional("Site trend", aria("Site trend")),
                optional("Telemetry", aria("Telemetry")),
                optional("Analytics introduction", aria("Analytics introduction"))
        );
    }

    public static List<UiElementSpec> reports() {
        return List.of(
                required("Reports surface", aria("Reports"), By.cssSelector("section.insights-reports-panel"),
                        heading("Generate & export"), heading("Reports"), heading("Reports unavailable")),
                optional("Generate & export", heading("Generate & export")),
                optional("Door openings tile", buttonText("Door openings")),
                optional("Power interruptions tile", buttonText("Power interruptions")),
                optional("Recurring problems tile", buttonText("Recurring problems")),
                optional("Asset complaint tile", buttonText("Asset complaint")),
                optional("Report basis", aria("Report basis")),
                optional("Run report", buttonText("Run report")),
                optional("CSV export", buttonText("CSV")),
                optional("PDF export", buttonText("PDF")),
                optional("Reports unavailable", heading("Reports unavailable"))
        );
    }

    public static List<UiElementSpec> maintenance() {
        return List.of(
                required("Maintenance & Energy heading",
                        heading("Maintenance & Energy"),
                        By.xpath("//h2[contains(.,'Maintenance')]")),
                required("Maintenance body or empty plant state",
                        By.xpath("//select[contains(.,'Selected equipment') or contains(.,'All equipment')]"),
                        By.xpath("//*[contains(normalize-space(.),'No equipment for this plant')]"),
                        By.xpath("//*[contains(normalize-space(.),'Schedules, risk and metered energy')]"),
                        aria("Equipment details")),
                optional("Equipment select",
                        By.xpath("//select[contains(.,'reefer') or contains(.,'FW-') or contains(.,'QA-') or contains(.,'equipment')]")),
                optional("Scope select Selected/All",
                        By.xpath("//select[contains(.,'Selected equipment') or contains(.,'All equipment')]")),
                optional("Sensor details", buttonText("Sensor details"), aria("All sensor channels")),
                optional("Close sensor details", aria("Close sensor details")),
                optional("Consumption / energy cue", By.xpath("//*[contains(normalize-space(.),'Consumption') or contains(normalize-space(.),'Energy')]")),
                optional("Refresh", aria("Refresh data"), buttonText("Refresh")),
                optional("Retry maintenance", buttonText("Retry maintenance")),
                optional("Registered channels", aria("Registered channels")),
                optional("Device event history", aria("Device event history")),
                optional("Device alerts", aria("Device alerts"))
        );
    }

    public static List<UiElementSpec> map() {
        return List.of(
                required("Map heading", heading("Map")),
                required("Map controls or positioned meta",
                        aria("Map controls"),
                        By.xpath("//button[normalize-space()='Satellite' or normalize-space()='Traffic' or normalize-space()='Fit fleet']"),
                        By.xpath("//*[contains(normalize-space(.),'positioned')]")),
                optional("Satellite", buttonText("Satellite")),
                optional("Traffic", buttonText("Traffic")),
                optional("Fit fleet", buttonText("Fit fleet")),
                optional("Street / Map basemap", buttonText("Street"), buttonText("Street map"),
                        By.xpath("//button[normalize-space()='Map']")),
                optional("Show route", buttonText("Show route")),
                optional("Refresh route", buttonText("Refresh route")),
                optional("Clear route", buttonText("Clear route")),
                optional("Vehicle", aria("Vehicle"), By.xpath("//*[contains(normalize-space(.),'Vehicle')]")),
                optional("Destination site", aria("Destination site")),
                optional("Site inventory", aria("Site inventory")),
                optional("Map marker legend", aria("Map marker legend")),
                optional("Available GPS positions", aria("Available GPS positions")),
                optional("GPS fix summary", aria("GPS fix summary")),
                optional("Map region", By.cssSelector("div.fleet-google-map, [aria-label*='map' i], [aria-label*='Map']")),
                optional("Location history", aria("Location history"))
        );
    }

    public static List<UiElementSpec> administration() {
        return List.of(
                required("Administration heading",
                        heading("Administration"), heading("Setup"),
                        By.xpath("//h2[contains(.,'Administration') or contains(.,'Setup')]")),
                required("Administration sections nav", aria("Administration sections"),
                        By.cssSelector("nav.setup-admin-nav")),
                required("Employee & team management",
                        By.xpath("//nav[contains(@class,'setup-admin-nav')]//button[contains(.,'Employee')]"),
                        aria("Employee and team management")),
                required("Plant management",
                        By.xpath("//nav[contains(@class,'setup-admin-nav')]//button[contains(.,'Plant management')]"),
                        aria("Plant management")),
                required("Operational settings",
                        By.xpath("//nav[contains(@class,'setup-admin-nav')]//button[contains(.,'Operational settings')]"),
                        aria("Operational settings")),
                required("Monitoring estate",
                        By.xpath("//nav[contains(@class,'setup-admin-nav')]//button[contains(.,'Monitoring estate')]")),
                optional("Filter team directory", aria("Filter team directory")),
                optional("Employee directory table", aria("Employee directory table"),
                        By.cssSelector("table.tenant-team-directory__table")),
                optional("Employee directory pagination", aria("Employee directory pagination")),
                optional("Create employee form", aria("Create employee and assign plants"),
                        buttonText("Create employee")),
                optional("Operational team", aria("Operational team")),
                optional("Operational team directory", aria("Operational team directory")),
                optional("Users and roles", aria("Users and roles")),
                optional("Plant directory", aria("Plant directory")),
                optional("Register plant", aria("Register plant"), buttonText("Register plant")),
                optional("Current registered estate", aria("Current registered estate")),
                optional("Registered estate summary", aria("Registered estate summary")),
                optional("Monitoring setup workflow", aria("Monitoring setup workflow")),
                optional("Rows per page", aria("Rows per page"))
        );
    }

    public static List<UiElementSpec> organisationDashboard() {
        return List.of(
                required("Platform home / dashboard", aria("Platform dashboard"), aria("Platform home"),
                        By.cssSelector("div.platform-home, header.platform-home-header"),
                        heading("Dashboard"), heading("Organisation home")),
                required("Nav Dashboard", By.linkText("Dashboard")),
                required("Nav Tenants list", By.linkText("Tenants list")),
                required("Nav Create tenant", By.linkText("Create tenant")),
                optional("Total tenants KPI", By.xpath("//*[contains(normalize-space(.),'TOTAL TENANTS') or contains(normalize-space(.),'Total tenants')]")),
                optional("Active tenants KPI", By.xpath("//*[contains(normalize-space(.),'ACTIVE TENANTS') or contains(normalize-space(.),'Active tenants')]")),
                optional("Suspended tenants KPI", By.xpath("//*[contains(normalize-space(.),'SUSPENDED') or contains(normalize-space(.),'Suspended')]")),
                optional("Tenants by lifecycle status", aria("Tenants by lifecycle status")),
                optional("Recently added tenants preview", aria("Recently added tenants preview")),
                optional("API not available empty state",
                        By.xpath("//*[contains(normalize-space(.),'API not available') or contains(normalize-space(.),'Not available')]")),
                optional("Refresh", buttonText("Refresh")),
                optional("Customer tenants", aria("Customer tenants"))
        );
    }

    public static List<UiElementSpec> organisationTenantsList() {
        return List.of(
                required("Tenants list heading", heading("Tenants list")),
                required("Search tenants", aria("Search tenants by name or code"),
                        By.cssSelector("input[placeholder*='Search tenants']")),
                optional("Status filter",
                        By.xpath("//select[contains(.,'All statuses') or contains(.,'Trial') or contains(.,'Active')]")),
                optional("View details", buttonText("View details"), buttonText("View")),
                optional("Tenant pages", aria("Tenant pages")),
                optional("Select page", aria("Select page")),
                optional("Rows per page", aria("Rows per page"))
        );
    }

    public static List<UiElementSpec> organisationCreateTenant() {
        return List.of(
                required("Create tenant heading",
                        heading("Create tenant"),
                        By.xpath("//h1[contains(.,'Create')] | //h2[contains(.,'Create')]")),
                required("Company / customer name", aria("Company / customer name"),
                        By.cssSelector("input[placeholder*='Company'], input[placeholder*='customer name']")),
                required("Tenant code", aria("Tenant code"),
                        By.cssSelector("input[placeholder*='Tenant code'], input[aria-label='Tenant code']")),
                required("Create customer tenant submit (visible, do not click)",
                        aria("Create customer tenant"), buttonText("Create customer tenant")),
                optional("Tenant activation", aria("Tenant activation")),
                optional("Provisioned Production Head sign-in", aria("Provisioned Production Head sign-in")),
                optional("Select tenant", aria("Select tenant"))
        );
    }

    public static List<UiElementSpec> landingUnauthenticated() {
        return List.of(
                required("Landing Sign in", By.cssSelector("button.lp-landing-signin"), buttonText("Sign in")),
                optional("Request demo", buttonText("Request demo")),
                optional("Explore readings", buttonText("Explore readings")),
                optional("Illustrative readings", aria("Illustrative readings"))
        );
    }
}
