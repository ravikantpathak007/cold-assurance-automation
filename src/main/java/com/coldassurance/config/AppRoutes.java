package com.coldassurance.config;

import com.coldassurance.constants.FrameworkEnums.AppRoute;

/**
 * @deprecated Use {@link com.coldassurance.constants.FrameworkEnums.AppRoute} instead.
 * Kept as a thin bridge so older imports keep compiling during migration.
 */
@Deprecated(since = "1.0.0", forRemoval = false)
public final class AppRoutes {

    public static final String TRIAGE_BOARD = AppRoute.TRIAGE_BOARD.path();
    public static final String ASSETS = AppRoute.ASSETS.path();
    public static final String ALARMS = AppRoute.ALARMS.path();
    public static final String INCIDENTS_AND_QA = AppRoute.INCIDENTS_AND_QA.path();
    public static final String HISTORY = AppRoute.HISTORY.path();
    public static final String REPORTS = AppRoute.REPORTS.path();
    public static final String MAINTENANCE = AppRoute.MAINTENANCE.path();
    public static final String MAP = AppRoute.MAP.path();
    public static final String ADMINISTRATION = AppRoute.ADMINISTRATION.path();
    public static final String DEVICE_SECURITY = AppRoute.DEVICE_SECURITY.path();
    public static final String TENANT_PREVIEW = AppRoute.TENANT_PREVIEW.path();
    public static final String TENANTS = AppRoute.TENANTS.path();
    public static final String PLATFORM_DASHBOARD = AppRoute.PLATFORM_DASHBOARD.path();
    public static final String PLATFORM_TENANTS = AppRoute.PLATFORM_TENANTS.path();
    public static final String PLATFORM_CREATE = AppRoute.PLATFORM_CREATE.path();
    public static final String PROFILE = AppRoute.PROFILE.path();

    public static final String NAME_TRIAGE = AppRoute.TRIAGE_BOARD.displayName();
    public static final String NAME_ASSETS = AppRoute.ASSETS.displayName();
    public static final String NAME_ALARMS = AppRoute.ALARMS.displayName();
    public static final String NAME_INCIDENTS_QA = AppRoute.INCIDENTS_AND_QA.displayName();
    public static final String NAME_HISTORY = AppRoute.HISTORY.displayName();
    public static final String NAME_REPORTS = AppRoute.REPORTS.displayName();
    public static final String NAME_MAINTENANCE = AppRoute.MAINTENANCE.displayName();
    public static final String NAME_MAP = AppRoute.MAP.displayName();
    public static final String NAME_ADMINISTRATION = AppRoute.ADMINISTRATION.displayName();
    public static final String NAME_ORG_HOME = AppRoute.ORG_HOME.displayName();
    public static final String NAME_PLATFORM_DASHBOARD = AppRoute.PLATFORM_DASHBOARD.displayName();
    public static final String NAME_PLATFORM_TENANTS = AppRoute.PLATFORM_TENANTS.displayName();
    public static final String NAME_PLATFORM_CREATE = AppRoute.PLATFORM_CREATE.displayName();

    private AppRoutes() {
    }

    public static String asHash(String path) {
        return AppRoute.asHash(path);
    }
}
