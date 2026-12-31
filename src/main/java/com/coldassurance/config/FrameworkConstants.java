package com.coldassurance.config;

import com.coldassurance.constants.FrameworkEnums.ArtifactDir;
import com.coldassurance.constants.FrameworkEnums.ConfigKey;
import com.coldassurance.constants.FrameworkEnums.Project;

/**
 * @deprecated Use {@link com.coldassurance.constants.FrameworkEnums} nested enums instead
 * ({@link Project}, {@link ConfigKey}, {@link ArtifactDir}).
 */
@Deprecated(since = "1.0.0", forRemoval = false)
public final class FrameworkConstants {

    public static final String PROJECT_NAME = Project.NAME.value();
    public static final String DEFAULT_ENVIRONMENT = Project.DEFAULT_ENVIRONMENT.value();
    public static final String CONFIG_RESOURCE_DIR = Project.CONFIG_RESOURCE_DIR.value();
    public static final String PROPERTIES_EXTENSION = Project.PROPERTIES_EXTENSION.value();
    public static final String ENV_VAR_PREFIX = Project.ENV_VAR_PREFIX.value();

    public static final String KEY_ENVIRONMENT = ConfigKey.ENVIRONMENT.key();
    public static final String KEY_BASE_URL = ConfigKey.BASE_URL.key();
    public static final String KEY_BROWSER = ConfigKey.BROWSER.key();
    public static final String KEY_HEADLESS = ConfigKey.HEADLESS.key();
    public static final String KEY_IMPLICIT_WAIT = ConfigKey.IMPLICIT_WAIT.key();
    public static final String KEY_EXPLICIT_WAIT = ConfigKey.EXPLICIT_WAIT.key();
    public static final String KEY_PAGE_LOAD_TIMEOUT = ConfigKey.PAGE_LOAD_TIMEOUT.key();
    public static final String KEY_API_BASE_URI = ConfigKey.API_BASE_URI.key();
    public static final String KEY_MQTT_BROKER_URL = ConfigKey.MQTT_BROKER_URL.key();
    public static final String KEY_DB_PASSWORD = ConfigKey.DB_PASSWORD.key();
    public static final String KEY_MQTT_PASSWORD = ConfigKey.MQTT_PASSWORD.key();
    public static final String KEY_AUTH_TOKEN = ConfigKey.AUTH_TOKEN.key();

    public static final String SCREENSHOT_DIR = ArtifactDir.SCREENSHOTS.path();
    public static final String LOGS_DIR = ArtifactDir.LOGS.path();

    private FrameworkConstants() {
    }
}
