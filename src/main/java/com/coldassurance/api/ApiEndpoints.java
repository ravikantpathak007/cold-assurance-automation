package com.coldassurance.api;

/**
 * Confirmed API paths observed in the QA SPA bundle and verified with live HTTP calls.
 * Add new constants only after contract confirmation.
 */
public final class ApiEndpoints {

    public static final String AUTH_SESSION = "/auth/session";
    public static final String AUTH_LOGOUT = "/auth/logout";

    public static final String ME_PROFILE = "/api/v1/me/profile";
    public static final String PLANTS = "/api/v1/plants";
    public static final String TENANTS = "/api/v1/tenants";
    public static final String TENANT_USERS = "/api/v1/tenant-users";
    public static final String ASSURANCE = "/api/v1/assurance";
    public static final String NOTIFICATION_READS = "/api/notification-reads";

    /** Response header observed on QA: {@code x-request-id}. */
    public static final String HEADER_REQUEST_ID = "x-request-id";

    private ApiEndpoints() {
    }
}
