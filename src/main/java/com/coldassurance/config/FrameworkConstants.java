package com.coldassurance.config;

/**
 * Framework-wide constants that are not environment-specific.
 * Sensitive values must never be placed here — use environment variables
 * or approved secret stores via {@link ConfigReader}.
 */
public final class FrameworkConstants {

    public static final String PROJECT_NAME = "Cold Assurance QA Automation";
    public static final String DEFAULT_ENVIRONMENT = "qa";

    public static final String CONFIG_RESOURCE_DIR = "config/";
    public static final String PROPERTIES_EXTENSION = ".properties";

    public static final String ENV_VAR_PREFIX = "CA_";

    /** System property / env keys for common overrides. */
    public static final String KEY_ENVIRONMENT = "environment";
    public static final String KEY_BASE_URL = "base.url";
    public static final String KEY_BROWSER = "browser";
    public static final String KEY_HEADLESS = "headless";
    public static final String KEY_IMPLICIT_WAIT = "implicit.wait";
    public static final String KEY_EXPLICIT_WAIT = "explicit.wait";
    public static final String KEY_PAGE_LOAD_TIMEOUT = "page.load.timeout";
    public static final String KEY_API_BASE_URI = "api.base.uri";
    public static final String KEY_MQTT_BROKER_URL = "mqtt.broker.url";

    /** Credential keys — values resolved from env vars only, never from committed files. */
    public static final String KEY_DB_PASSWORD = "db.password";
    public static final String KEY_MQTT_PASSWORD = "mqtt.password";
    public static final String KEY_AUTH_TOKEN = "auth.token";

    public static final String SCREENSHOT_DIR = "screenshots";
    public static final String LOGS_DIR = "logs";

    private FrameworkConstants() {
        // utility class
    }
}
