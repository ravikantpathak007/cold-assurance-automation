package com.coldassurance.tests.base;

import com.coldassurance.config.ConfigReader;
import com.coldassurance.config.EnvironmentConfig;
import com.coldassurance.config.FrameworkConstants;
import com.coldassurance.reporting.ReportContext;
import com.coldassurance.utils.LoggerUtil;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.apache.logging.log4j.Logger;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

/**
 * Stage 1 validation: configuration, logging, and environment wiring.
 * Does not exercise the application UI — that begins in Stage 2.
 */
@Epic("Framework Foundation")
@Feature("Configuration")
public class FrameworkFoundationTest {

    private static final Logger LOG = LoggerUtil.getLogger(FrameworkFoundationTest.class);

    private EnvironmentConfig environmentConfig;

    @BeforeClass(alwaysRun = true)
    public void setUp() {
        environmentConfig = EnvironmentConfig.get();
        ReportContext.attachEnvironmentInfo();
        LOG.info("Foundation tests running against environment '{}'", environmentConfig.environment());
    }

    @Test(groups = {"bvt", "regression", "smoke", "foundation"},
            description = "Verify configuration loads for the active environment with a valid base URL")
    @Story("Environment configuration loads")
    @Description("Verifies ConfigReader resolves the active environment and required base URL.")
    public void configurationLoadsForActiveEnvironment() {
        ConfigReader reader = ConfigReader.getInstance();

        Assert.assertNotNull(reader.getActiveEnvironment(), "Active environment must be set");
        Assert.assertFalse(reader.getActiveEnvironment().isBlank(), "Active environment must not be blank");

        String baseUrl = environmentConfig.baseUrl();
        Assert.assertTrue(baseUrl.startsWith("https://"),
                "QA base URL must be HTTPS. Actual: " + baseUrl);
        Assert.assertTrue(baseUrl.contains("coldchain-qa.kadellabs.com")
                        || "local".equalsIgnoreCase(environmentConfig.environment()),
                "Unexpected base URL for Cold Assurance QA: " + baseUrl);

        LOG.info("Resolved base.url={}", baseUrl);
    }

    @Test(groups = {"bvt", "regression", "smoke", "foundation"},
            description = "Verify browser and wait settings are configured with sane defaults")
    @Story("Browser and wait defaults")
    @Description("Verifies browser and wait settings are present with sane defaults.")
    public void browserAndWaitSettingsAreConfigured() {
        Assert.assertFalse(environmentConfig.browser().isBlank(), "Browser must be configured");
        Assert.assertTrue(environmentConfig.explicitWaitSeconds() > 0,
                "Explicit wait must be greater than zero");
        Assert.assertTrue(environmentConfig.pageLoadTimeoutSeconds() > 0,
                "Page load timeout must be greater than zero");
        Assert.assertEquals(environmentConfig.implicitWaitSeconds(), 0,
                "Implicit wait should remain 0; prefer explicit waits");

        LOG.info("browser={} headless={} explicitWait={}s pageLoad={}s",
                environmentConfig.browser(),
                environmentConfig.headless(),
                environmentConfig.explicitWaitSeconds(),
                environmentConfig.pageLoadTimeoutSeconds());
    }

    @Test(groups = {"regression", "smoke", "foundation"},
            description = "Verify sensitive keys are not present in committed properties files")
    @Story("Sensitive values are not loaded from committed files")
    @Description("Confirms password/token keys are absent unless supplied via environment variables.")
    public void sensitiveKeysAreNotPresentInCommittedProperties() {
        ConfigReader reader = ConfigReader.getInstance();

        // Without CA_AUTH_TOKEN / CA_DB_PASSWORD set, these must be empty — not hardcoded.
        Assert.assertTrue(reader.getOptional(FrameworkConstants.KEY_AUTH_TOKEN).isEmpty()
                        || System.getenv(ConfigReader.toEnvVarName(FrameworkConstants.KEY_AUTH_TOKEN)) != null
                        || System.getProperty(FrameworkConstants.KEY_AUTH_TOKEN) != null,
                "Auth token must only resolve from env/system property, never from committed files");

        Assert.assertTrue(reader.getOptional(FrameworkConstants.KEY_DB_PASSWORD).isEmpty()
                        || System.getenv(ConfigReader.toEnvVarName(FrameworkConstants.KEY_DB_PASSWORD)) != null
                        || System.getProperty(FrameworkConstants.KEY_DB_PASSWORD) != null,
                "DB password must only resolve from env/system property");

        LOG.info("Sensitive-key isolation check passed (no committed credentials detected).");
    }

    @Test(groups = {"regression", "foundation"},
            description = "Verify environment variable naming convention maps property keys to CA_* names")
    @Story("Environment variable key mapping")
    @Description("Verifies property keys map to CA_* environment variable names.")
    public void envVarNamingConventionIsConsistent() {
        Assert.assertEquals(ConfigReader.toEnvVarName("base.url"), "CA_BASE_URL");
        Assert.assertEquals(ConfigReader.toEnvVarName("auth.token"), "CA_AUTH_TOKEN");
        Assert.assertEquals(ConfigReader.toEnvVarName(FrameworkConstants.KEY_ENVIRONMENT), "CA_ENVIRONMENT");
    }
}
