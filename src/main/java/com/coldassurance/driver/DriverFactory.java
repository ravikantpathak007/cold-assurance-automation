package com.coldassurance.driver;

import com.coldassurance.config.EnvironmentConfig;
import com.coldassurance.utils.LoggerUtil;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

import java.time.Duration;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Creates and configures WebDriver instances. Selenium Manager resolves drivers automatically.
 */
public final class DriverFactory {

    private static final Logger LOG = LoggerUtil.getLogger(DriverFactory.class);

    private DriverFactory() {
    }

    public static WebDriver createDriver() {
        return createDriver(EnvironmentConfig.get());
    }

    public static WebDriver createDriver(EnvironmentConfig config) {
        String browser = config.browser().toLowerCase(Locale.ROOT);
        LOG.info("Creating WebDriver for browser='{}' headless={}", browser, config.headless());

        WebDriver driver = switch (browser) {
            case "firefox" -> new FirefoxDriver(firefoxOptions(config));
            case "edge", "msedge" -> new EdgeDriver(edgeOptions(config));
            case "chrome" -> new ChromeDriver(chromeOptions(config));
            default -> throw new IllegalArgumentException("Unsupported browser: " + browser);
        };

        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(config.implicitWaitSeconds()));
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(config.pageLoadTimeoutSeconds()));
        driver.manage().timeouts().scriptTimeout(Duration.ofSeconds(config.explicitWaitSeconds()));

        if (config.maximizeWindow() && !config.headless()) {
            driver.manage().window().maximize();
        }

        DriverManager.setDriver(driver);
        return driver;
    }

    public static void quitDriver() {
        if (!DriverManager.hasDriver()) {
            return;
        }
        try {
            DriverManager.getDriver().quit();
            LOG.info("WebDriver quit successfully");
        } catch (Exception ex) {
            LOG.warn("Error while quitting WebDriver: {}", ex.getMessage());
        } finally {
            DriverManager.unload();
        }
    }

    private static ChromeOptions chromeOptions(EnvironmentConfig config) {
        ChromeOptions options = new ChromeOptions();
        if (config.headless()) {
            options.addArguments("--headless=new");
        }
        options.addArguments("--disable-gpu", "--window-size=1920,1080", "--no-sandbox",
                "--disable-dev-shm-usage", "--remote-allow-origins=*");
        Map<String, Object> prefs = new HashMap<>();
        prefs.put("credentials_enable_service", false);
        prefs.put("profile.password_manager_enabled", false);
        options.setExperimentalOption("prefs", prefs);
        return options;
    }

    private static FirefoxOptions firefoxOptions(EnvironmentConfig config) {
        FirefoxOptions options = new FirefoxOptions();
        if (config.headless()) {
            options.addArguments("-headless");
        }
        options.addArguments("--width=1920", "--height=1080");
        return options;
    }

    private static EdgeOptions edgeOptions(EnvironmentConfig config) {
        EdgeOptions options = new EdgeOptions();
        if (config.headless()) {
            options.addArguments("--headless=new");
        }
        options.addArguments("--disable-gpu", "--window-size=1920,1080", "--remote-allow-origins=*");
        return options;
    }
}
