package com.coldassurance.config;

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
        String url = config.getRequired(FrameworkConstants.KEY_BASE_URL);
        return url.endsWith("/") ? url : url + "/";
    }

    public String browser() {
        return config.get(FrameworkConstants.KEY_BROWSER, "chrome");
    }

    public boolean headless() {
        return config.getBoolean(FrameworkConstants.KEY_HEADLESS, false);
    }

    public int implicitWaitSeconds() {
        return config.getInt(FrameworkConstants.KEY_IMPLICIT_WAIT, 0);
    }

    public int explicitWaitSeconds() {
        return config.getInt(FrameworkConstants.KEY_EXPLICIT_WAIT, 15);
    }

    public int pageLoadTimeoutSeconds() {
        return config.getInt(FrameworkConstants.KEY_PAGE_LOAD_TIMEOUT, 30);
    }

    /**
     * API base URI. Empty until the development team confirms the API gateway URL.
     */
    public String apiBaseUri() {
        return config.get(FrameworkConstants.KEY_API_BASE_URI, "");
    }

    /**
     * MQTT broker URL. Empty until an approved isolated test broker is confirmed.
     */
    public String mqttBrokerUrl() {
        return config.get(FrameworkConstants.KEY_MQTT_BROKER_URL, "");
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
        return config.getOptional(FrameworkConstants.KEY_AUTH_TOKEN).orElse("");
    }

    public boolean hasAuthToken() {
        return !authToken().isBlank();
    }

    public ConfigReader raw() {
        return config;
    }
}
