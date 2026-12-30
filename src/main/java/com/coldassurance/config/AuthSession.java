package com.coldassurance.config;

import com.coldassurance.utils.LoggerUtil;
import org.apache.logging.log4j.Logger;

/**
 * Abstraction for gateway-based authentication.
 * <p>
 * Cold Assurance uses Cognito hosted UI (no in-app password form).
 * Automated authenticated tests require either:
 * <ul>
 *   <li>{@code CA_AUTH_TOKEN} — bearer token for API, or</li>
 *   <li>Interactive Cognito credentials via env vars / {@code local.secrets.properties}</li>
 * </ul>
 */
public final class AuthSession {

    private static final Logger LOG = LoggerUtil.getLogger(AuthSession.class);

    private final EnvironmentConfig config;
    private final ConfigReader reader;

    private AuthSession(EnvironmentConfig config) {
        this.config = config;
        this.reader = ConfigReader.getInstance();
    }

    public static AuthSession current() {
        return new AuthSession(EnvironmentConfig.get());
    }

    public boolean isAuthenticatedSessionAvailable() {
        boolean available = config.hasAuthToken() || hasInteractiveCredentials(TestRole.PRODUCTION_HEAD)
                || hasInteractiveCredentials(TestRole.ORG_SUPERADMIN);
        if (!available) {
            LOG.info("No CA_AUTH_TOKEN or Cognito credentials present — authenticated tests will be skipped.");
        }
        return available;
    }

    public boolean hasInteractiveCredentials(TestRole role) {
        return username(role).filter(s -> !s.isBlank()).isPresent()
                && password(role).filter(s -> !s.isBlank()).isPresent();
    }

    public String requireUsername(TestRole role) {
        return username(role).orElseThrow(() -> new IllegalStateException(
                "Missing username for " + role + ". Set " + ConfigReader.toEnvVarName(role.usernameKey())
                        + " or local.secrets.properties"));
    }

    public String requirePassword(TestRole role) {
        return password(role).orElseThrow(() -> new IllegalStateException(
                "Missing password for " + role + ". Set " + ConfigReader.toEnvVarName(role.passwordKey())
                        + " or local.secrets.properties"));
    }

    public java.util.Optional<String> username(TestRole role) {
        return reader.getOptional(role.usernameKey());
    }

    public java.util.Optional<String> password(TestRole role) {
        return reader.getOptional(role.passwordKey());
    }

    public String sessionToken() {
        return config.authToken();
    }

    public String skipReason() {
        return "Authenticated session not configured. "
                + "Provide Cognito credentials in local.secrets.properties "
                + "(or CA_AUTH_PRODUCTION_HEAD_* / CA_AUTH_ORG_SUPERADMIN_* env vars), "
                + "or set CA_AUTH_TOKEN. Gateway auth cannot be bypassed.";
    }
}
