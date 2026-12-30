package com.coldassurance.utils;

import com.coldassurance.config.EnvironmentConfig;
import com.coldassurance.driver.DriverManager;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/**
 * Explicit-wait helpers. Prefer these over Thread.sleep().
 */
public final class WaitUtils {

    private WaitUtils() {
    }

    public static WebDriverWait defaultWait() {
        return new WebDriverWait(
                DriverManager.getDriver(),
                Duration.ofSeconds(EnvironmentConfig.get().explicitWaitSeconds()));
    }

    public static WebDriverWait waitFor(Duration timeout) {
        return new WebDriverWait(DriverManager.getDriver(), timeout);
    }

    public static WebElement visible(By locator) {
        return defaultWait().until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    public static WebElement clickable(By locator) {
        return defaultWait().until(ExpectedConditions.elementToBeClickable(locator));
    }

    public static WebElement present(By locator) {
        return defaultWait().until(ExpectedConditions.presenceOfElementLocated(locator));
    }

    public static boolean invisible(By locator) {
        return defaultWait().until(ExpectedConditions.invisibilityOfElementLocated(locator));
    }

    public static boolean titleContains(String fragment) {
        return defaultWait().until(ExpectedConditions.titleContains(fragment));
    }

    public static boolean urlContains(String fragment) {
        return defaultWait().until(ExpectedConditions.urlContains(fragment));
    }

    public static List<WebElement> visibles(By locator) {
        return defaultWait().until(ExpectedConditions.visibilityOfAllElementsLocatedBy(locator));
    }

    /**
     * Waits until the SPA leaves the session-check splash (or timeout).
     * Safe no-op if the splash never appears.
     */
    public static void waitForSpaReady(By sessionCheckLocator, Duration timeout) {
        WebDriver driver = DriverManager.getDriver();
        WebDriverWait wait = new WebDriverWait(driver, timeout);
        try {
            wait.until(d -> {
                List<WebElement> splash = d.findElements(sessionCheckLocator);
                boolean splashGone = splash.isEmpty() || splash.stream().noneMatch(WebElement::isDisplayed);
                Object readyState = ((JavascriptExecutor) d).executeScript("return document.readyState");
                return splashGone && "complete".equals(readyState);
            });
        } catch (Exception ex) {
            LoggerUtil.getLogger(WaitUtils.class)
                    .debug("SPA ready wait ended: {}", ex.getMessage());
        }
    }
}
