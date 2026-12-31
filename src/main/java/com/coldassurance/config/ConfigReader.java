package com.coldassurance.config;

import com.coldassurance.constants.FrameworkEnums.ConfigKey;
import com.coldassurance.constants.FrameworkEnums.Project;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.Properties;

/**
 * Loads environment-specific property files and applies layered overrides:
 * <ol>
 *   <li>classpath {@code config/&lt;env&gt;.properties}</li>
 *   <li>JVM system properties ({@code -Dkey=value})</li>
 *   <li>OS environment variables ({@code CA_KEY} mapped from {@code key})</li>
 *   <li>gitignored {@code local.secrets.properties} (sensitive + auth usernames)</li>
 * </ol>
 * Sensitive keys are never read from committed property files.
 */
public final class ConfigReader {

    private static final Logger LOG = LogManager.getLogger(ConfigReader.class);

    private static final ConfigReader INSTANCE = new ConfigReader();

    private final Properties properties = new Properties();
    private final Properties secrets = new Properties();
    private final String activeEnvironment;

    private ConfigReader() {
        this.activeEnvironment = resolveEnvironment();
        loadPropertiesFile(Project.DEFAULT_ENVIRONMENT.value());
        if (!Project.DEFAULT_ENVIRONMENT.value().equalsIgnoreCase(activeEnvironment)) {
            loadPropertiesFile(activeEnvironment);
        }
        loadLocalSecretsFile();
        LOG.info("Configuration loaded for environment='{}'", activeEnvironment);
    }

    public static ConfigReader getInstance() {
        return INSTANCE;
    }

    public String getActiveEnvironment() {
        return activeEnvironment;
    }

    public String getRequired(String key) {
        return getOptional(key).orElseThrow(() ->
                new IllegalStateException("Required configuration key missing: " + key));
    }

    public String get(String key, String defaultValue) {
        return getOptional(key).orElse(defaultValue);
    }

    public Optional<String> getOptional(String key) {
        Objects.requireNonNull(key, "key");

        if (isSensitiveKey(key)) {
            return resolveSensitive(key);
        }

        String fromSystem = System.getProperty(key);
        if (isPresent(fromSystem)) {
            return Optional.of(fromSystem.trim());
        }

        String fromEnv = System.getenv(toEnvVarName(key));
        if (isPresent(fromEnv)) {
            return Optional.of(fromEnv.trim());
        }

        String fromSecrets = secrets.getProperty(key);
        if (isPresent(fromSecrets)) {
            return Optional.of(fromSecrets.trim());
        }

        String fromFile = properties.getProperty(key);
        if (isPresent(fromFile)) {
            return Optional.of(fromFile.trim());
        }

        return Optional.empty();
    }

    public int getInt(String key, int defaultValue) {
        return getOptional(key).map(Integer::parseInt).orElse(defaultValue);
    }

    public boolean getBoolean(String key, boolean defaultValue) {
        return getOptional(key).map(Boolean::parseBoolean).orElse(defaultValue);
    }

    public Properties asProperties() {
        Properties copy = new Properties();
        copy.putAll(properties);
        return copy;
    }

    private String resolveEnvironment() {
        String fromSystem = System.getProperty(ConfigKey.ENVIRONMENT.key());
        if (isPresent(fromSystem)) {
            return fromSystem.trim().toLowerCase(Locale.ROOT);
        }
        String fromEnv = System.getenv(toEnvVarName(ConfigKey.ENVIRONMENT.key()));
        if (isPresent(fromEnv)) {
            return fromEnv.trim().toLowerCase(Locale.ROOT);
        }
        return Project.DEFAULT_ENVIRONMENT.value();
    }

    private void loadPropertiesFile(String environment) {
        String resourcePath = Project.CONFIG_RESOURCE_DIR.value()
                + environment
                + Project.PROPERTIES_EXTENSION.value();
        try (InputStream stream = Thread.currentThread()
                .getContextClassLoader()
                .getResourceAsStream(resourcePath)) {
            if (stream == null) {
                LOG.warn("Configuration resource not found on classpath: {}", resourcePath);
                return;
            }
            Properties loaded = new Properties();
            loaded.load(stream);
            stripSensitiveKeys(loaded, resourcePath);
            properties.putAll(loaded);
            LOG.debug("Loaded configuration resource: {}", resourcePath);
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to load configuration: " + resourcePath, ex);
        }
    }

    /**
     * Loads gitignored local secrets from disk. Never logs secret values.
     */
    private void loadLocalSecretsFile() {
        String override = System.getProperty("ca.secrets.file");
        Path[] candidates = override != null && !override.isBlank()
                ? new Path[]{Paths.get(override)}
                : new Path[]{
                    Paths.get("local.secrets.properties"),
                    Paths.get("config", "local.secrets.properties"),
                    Paths.get(System.getProperty("user.dir", "."), "local.secrets.properties")
                };

        for (Path path : candidates) {
            if (path == null || !Files.isRegularFile(path)) {
                continue;
            }
            try (InputStream stream = Files.newInputStream(path)) {
                secrets.load(stream);
                LOG.info("Loaded local secrets file from {}", path.toAbsolutePath().normalize());
                return;
            } catch (IOException ex) {
                throw new IllegalStateException("Failed to load secrets file: " + path, ex);
            }
        }
        LOG.info("No local.secrets.properties found — relying on environment variables for credentials");
    }

    private Optional<String> resolveSensitive(String key) {
        String fromEnv = System.getenv(toEnvVarName(key));
        if (isPresent(fromEnv)) {
            return Optional.of(fromEnv.trim());
        }
        String fromSystem = System.getProperty(key);
        if (isPresent(fromSystem)) {
            LOG.warn("Sensitive key '{}' supplied via system property; prefer environment variables.", key);
            return Optional.of(fromSystem.trim());
        }
        String fromSecrets = secrets.getProperty(key);
        if (isPresent(fromSecrets)) {
            return Optional.of(fromSecrets.trim());
        }
        return Optional.empty();
    }

    private void stripSensitiveKeys(Properties loaded, String resourcePath) {
        loaded.stringPropertyNames().stream()
                .filter(ConfigReader::isSensitiveKey)
                .forEach(key -> {
                    loaded.remove(key);
                    LOG.warn("Ignored sensitive key '{}' from committed resource {}. "
                                    + "Supply via environment variable {} or local.secrets.properties.",
                            key, resourcePath, toEnvVarName(key));
                });
    }

    private static boolean isSensitiveKey(String key) {
        String lower = key.toLowerCase(Locale.ROOT);
        return lower.contains("password")
                || lower.contains("secret")
                || lower.contains("token")
                || lower.contains("apikey")
                || lower.contains("api.key")
                || lower.endsWith(".credential");
    }

    /**
     * Maps {@code base.url} → {@code CA_BASE_URL}.
     */
    public static String toEnvVarName(String key) {
        return Project.ENV_VAR_PREFIX.value()
                + key.replace('.', '_').toUpperCase(Locale.ROOT);
    }

    private static boolean isPresent(String value) {
        return value != null && !value.isBlank();
    }
}
