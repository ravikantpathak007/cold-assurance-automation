package com.coldassurance.api;

import io.restassured.response.Response;

/**
 * High-level API operations for confirmed endpoints only.
 */
public final class ApiClient {

    private ApiClient() {
    }

    /**
     * {@code GET /auth/session} — confirmed on QA; returns authentication state without requiring a token.
     */
    public static Response getAuthSession() {
        return RequestBuilder.get(ApiEndpoints.AUTH_SESSION);
    }

    /**
     * {@code GET /api/v1/me/profile} — requires authenticated session (401 when anonymous).
     */
    public static Response getMyProfile() {
        return RequestBuilder.get(ApiEndpoints.ME_PROFILE);
    }

    /**
     * {@code POST /auth/logout} — gateway logout endpoint used by the SPA account menu.
     */
    public static Response postLogout() {
        return RequestBuilder.post(ApiEndpoints.AUTH_LOGOUT);
    }
}
