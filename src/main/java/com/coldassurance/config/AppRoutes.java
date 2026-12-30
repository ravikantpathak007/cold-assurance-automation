package com.coldassurance.config;

/**
 * Confirmed hash routes extracted from the QA SPA bundle
 * ({@code assets/index-*.js} on https://coldchain-qa.kadellabs.com/).
 * <p>
 * Do not invent additional paths. Update only after re-inspecting the live app.
 */
public final class AppRoutes {

    public static final String TRIAGE_BOARD = "/operations";
    public static final String ASSETS = "/assets";
    public static final String ALARMS = "/incidents";
    public static final String INCIDENTS_AND_QA = "/assurance";
    public static final String HISTORY = "/insights";
    public static final String REPORTS = "/insights?section=reports";
    public static final String MAINTENANCE = "/reliability";
    public static final String MAP = "/map";
    public static final String ADMINISTRATION = "/setup";
    public static final String DEVICE_SECURITY = "/system";

    /** Organisation Superadmin tenant selection / preview entry (legacy aliases). */
    public static final String TENANT_PREVIEW = "/tenant-preview";
    public static final String TENANTS = "/tenants";

    /** Organisation Superadmin platform routes (live-confirmed 2026-12-29). */
    public static final String PLATFORM_DASHBOARD = "/platform/dashboard";
    public static final String PLATFORM_TENANTS = "/platform/tenants";
    public static final String PLATFORM_CREATE = "/platform/create";

    public static final String PROFILE = "/profile";

    /** Display names as defined in the SPA navigation arrays. */
    public static final String NAME_TRIAGE = "Triage board";
    public static final String NAME_ASSETS = "Assets";
    public static final String NAME_ALARMS = "Alarms";
    public static final String NAME_INCIDENTS_QA = "Incidents & QA";
    public static final String NAME_HISTORY = "History";
    public static final String NAME_REPORTS = "Reports";
    public static final String NAME_MAINTENANCE = "Maintenance";
    public static final String NAME_MAP = "Map";
    public static final String NAME_ADMINISTRATION = "Administration";
    public static final String NAME_ORG_HOME = "Organisation home";
    public static final String NAME_PLATFORM_DASHBOARD = "Dashboard";
    public static final String NAME_PLATFORM_TENANTS = "Tenants list";
    public static final String NAME_PLATFORM_CREATE = "Create tenant";

    private AppRoutes() {
    }

    public static String asHash(String path) {
        String normalised = path.startsWith("/") ? path : "/" + path;
        return "#" + normalised;
    }
}
