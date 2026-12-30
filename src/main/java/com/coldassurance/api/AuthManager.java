package com.coldassurance.api;

import com.coldassurance.config.AuthSession;
import com.coldassurance.config.EnvironmentConfig;
import com.coldassurance.utils.LoggerUtil;
import org.apache.logging.log4j.Logger;

/**
 * Gateway authentication helper for API calls.
 * <p>
 * QA uses Cognito ({@code idp: cognito} from {@code GET /auth/session}).
 * Tokens must be supplied via {@code CA_AUTH_TOKEN}; interactive Cognito UI
 * credentials are not used as API bearer tokens.
 */
public final class AuthManager {

    private static final Logger LOG = LoggerUtil.getLogger(AuthManager.class);

    private AuthManager() {
    }

    public static boolean hasBearerToken() {
        return EnvironmentConfig.get().hasAuthToken();
    }

    public static String bearerHeaderValue() {
        if (!hasBearerToken()) {
            throw new IllegalStateException(
                    "CA_AUTH_TOKEN is not set. Interactive Cognito credentials cannot be used as an API bearer token.");
        }
        return "Bearer " + AuthSession.current().sessionToken();
    }

    public static void logAuthMode() {
        if (hasBearerToken()) {
            LOG.info("API auth: Bearer token present via CA_AUTH_TOKEN");
        } else {
            LOG.info("API auth: unauthenticated (no CA_AUTH_TOKEN) — only public/session endpoints permitted");
        }
    }
}
