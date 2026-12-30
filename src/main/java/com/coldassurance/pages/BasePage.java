package com.coldassurance.pages;

import com.coldassurance.config.EnvironmentConfig;
import com.coldassurance.driver.DriverManager;
import com.coldassurance.utils.LoggerUtil;
import com.coldassurance.utils.WaitUtils;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.Select;

/**
 * Shared Page Object behaviours: navigation, waits, and element interactions.
 * Hash-based SPA routes are handled via {@link #navigateToHash(String)}.
 */
public abstract class BasePage {

    protected final Logger log = LoggerUtil.getLogger(getClass());
    protected final EnvironmentConfig config = EnvironmentConfig.get();

    protected WebDriver driver() {
        return DriverManager.getDriver();
    }

    public void openBaseUrl() {
        String url = config.baseUrl();
        log.info("Navigating to {}", url);
        driver().get(url);
        waitForApplicationShell();
    }

    /**
     * Navigates within the SPA using hash routes confirmed from the QA bundle
     * (e.g. {@code #/operations}, {@code #/assets}). The SPA sets
     * {@code window.location.hash} to paths such as {@code /operations}.
     */
    public void navigateToHash(String hashRoute) {
        String path = hashRoute.startsWith("#") ? hashRoute.substring(1) : hashRoute;
        if (!path.startsWith("/")) {
            path = "/" + path;
        }
        String origin = config.baseUrl().replaceAll("/$", "");
        String current = driver().getCurrentUrl();
        if (current == null || !current.startsWith(origin)) {
            log.info("Opening base URL before hash navigate");
            driver().get(origin + "/");
            waitForApplicationShell();
        }
        log.info("SPA hash navigate -> #{}", path);
        ((JavascriptExecutor) driver()).executeScript("window.location.hash = arguments[0];", path);
        waitForApplicationShell();
    }

    /**
     * Waits for the gateway session-check splash to clear.
     */
    public void waitForApplicationShell() {
        By sessionCheck = By.xpath(
                "//*[contains(normalize-space(.),'Checking signed-in session')]");
        WaitUtils.waitForSpaReady(sessionCheck, java.time.Duration.ofSeconds(config.explicitWaitSeconds()));
    }

    protected WebElement findVisible(By locator) {
        return WaitUtils.visible(locator);
    }

    protected WebElement findClickable(By locator) {
        return WaitUtils.clickable(locator);
    }

    protected void click(By locator) {
        log.debug("Click {}", locator);
        findClickable(locator).click();
    }

    /** Prefer when overlays (brand, banners) intercept native clicks. */
    protected void jsClick(By locator) {
        WebElement element = findVisible(locator);
        ((JavascriptExecutor) driver()).executeScript("arguments[0].click();", element);
    }

    protected void jsClickWithRetry(By locator, int attempts) {
        RuntimeException last = null;
        for (int i = 0; i < attempts; i++) {
            try {
                scrollIntoView(locator);
                jsClick(locator);
                return;
            } catch (RuntimeException ex) {
                last = ex;
                waitForApplicationShell();
            }
        }
        if (last != null) {
            throw last;
        }
    }

    protected void type(By locator, String text) {
        WebElement element = findVisible(locator);
        element.clear();
        element.sendKeys(text);
    }

    protected void typeAndSubmit(By locator, String text) {
        WebElement element = findVisible(locator);
        element.clear();
        element.sendKeys(text, Keys.ENTER);
    }

    protected void selectByVisibleText(By locator, String visibleText) {
        new Select(findVisible(locator)).selectByVisibleText(visibleText);
    }

    protected void scrollIntoView(By locator) {
        WebElement element = WaitUtils.present(locator);
        ((JavascriptExecutor) driver()).executeScript(
                "arguments[0].scrollIntoView({block:'center'});", element);
    }

    protected boolean isDisplayed(By locator) {
        try {
            return findVisible(locator).isDisplayed();
        } catch (Exception ex) {
            return false;
        }
    }

    protected String textOf(By locator) {
        return findVisible(locator).getText().trim();
    }

    protected void hover(By locator) {
        new Actions(driver()).moveToElement(findVisible(locator)).perform();
    }

    public String pageTitle() {
        return driver().getTitle();
    }

    public String currentUrl() {
        return driver().getCurrentUrl();
    }

    public String currentHash() {
        String url = currentUrl();
        int idx = url.indexOf('#');
        return idx >= 0 ? url.substring(idx) : "";
    }
}
