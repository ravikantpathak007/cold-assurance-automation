package com.coldassurance.config;

import com.coldassurance.constants.FrameworkEnums.ConfigKey;

/**
 * Typed accessors for environment configuration used across UI, API, MQTT, and DB layers.
 * Values come from {@link ConfigReader}; credentials are never hardcoded.
 */
public final class EnvironmentConfig {

    private final ConfigReader config;

    private EnvironmentConfig(ConfigReader config) {
        this.config = config;
    }

    public static EnvironmentConfig get() {
        return new EnvironmentConfig(ConfigReader.getInstance());
    }

    public String environment() {
        return config.getActiveEnvironment();
    }

    public String baseUrl() {
        String url = config.getRequired(ConfigKey.BASE_URL.key());
        return url.endsWith("/") ? url : url + "/";
    }

    public String browser() {
        return config.get(ConfigKey.BROWSER.key(), "chrome");
    }

    public boolean headless() {
        return config.getBoolean(ConfigKey.HEADLESS.key(), false);
    }

    public int implicitWaitSeconds() {
        return config.getInt(ConfigKey.IMPLICIT_WAIT.key(), 0);
    }

    public int explicitWaitSeconds() {
        return config.getInt(ConfigKey.EXPLICIT_WAIT.key(), 15);
    }

    public int pageLoadTimeoutSeconds() {
        return config.getInt(ConfigKey.PAGE_LOAD_TIMEOUT.key(), 30);
    }

    /**
     * API base URI. Empty until the development team confirms the API gateway URL.
     */
    public String apiBaseUri() {
        return config.get(ConfigKey.API_BASE_URI.key(), "");
    }

    /**
     * MQTT broker URL. Empty until an approved isolated test broker is confirmed.
     */
    public String mqttBrokerUrl() {
        return config.get(ConfigKey.MQTT_BROKER_URL.key(), "");
    }

    public String windowMaximize() {
        return config.get("window.maximize", "true");
    }

    public boolean maximizeWindow() {
        return config.getBoolean("window.maximize", true);
    }

    public String screenshotOnFailure() {
        return config.get("screenshot.on.failure", "true");
    }

    public boolean captureScreenshotOnFailure() {
        return config.getBoolean("screenshot.on.failure", true);
    }

    /**
     * Optional authenticated session token for gateway-based auth.
     * Resolved only from environment variable {@code CA_AUTH_TOKEN} (or system property).
     */
    public String authToken() {
        return config.getOptional(ConfigKey.AUTH_TOKEN.key()).orElse("");
    }

    public boolean hasAuthToken() {
        return !authToken().isBlank();
    }

    public ConfigReader raw() {
        return config;
    }
}
