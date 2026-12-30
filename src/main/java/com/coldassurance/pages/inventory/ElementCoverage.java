package com.coldassurance.pages.inventory;

import com.coldassurance.driver.DriverManager;
import com.coldassurance.utils.LoggerUtil;
import com.coldassurance.utils.WaitUtils;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.testng.asserts.SoftAssert;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * Fast presence/visibility checks for page element inventories (no long waits per locator).
 */
public final class ElementCoverage {

    private static final Logger LOG = LoggerUtil.getLogger(ElementCoverage.class);

    private ElementCoverage() {
    }

    /**
     * Waits until any seed locator is visible, clears common loading cues, then scrolls the page
     * so below-the-fold regions are attached/displayed before inventory asserts.
     */
    public static void settlePage(By... seedLocators) {
        WebDriver driver = DriverManager.getDriver();
        JavascriptExecutor js = (JavascriptExecutor) driver;
        if (seedLocators != null && seedLocators.length > 0) {
            try {
                WaitUtils.waitFor(Duration.ofSeconds(20)).until(d -> {
                    for (By locator : seedLocators) {
                        if (isDisplayedNow(d, locator)) {
                            return true;
                        }
                    }
                    return false;
                });
            } catch (Exception ex) {
                LOG.warn("Page settle seed wait timed out: {}", ex.getMessage());
            }
        }
        try {
            WaitUtils.waitFor(Duration.ofSeconds(12)).until(d -> {
                List<WebElement> loading = d.findElements(By.xpath(
                        "//*[contains(normalize-space(.),'Loading') and (@role='status' or contains(@class,'status'))]"));
                return loading.stream().noneMatch(WebElement::isDisplayed);
            });
        } catch (Exception ignored) {
            // loading cue may persist or never appear
        }
        scrollThroughPage(js);
    }

    public static void assertInventory(String pageName, List<UiElementSpec> specs) {
        SoftAssert soft = new SoftAssert();
        List<String> missingRequired = new ArrayList<>();
        List<String> missingOptional = new ArrayList<>();
        WebDriver driver = DriverManager.getDriver();
        JavascriptExecutor js = (JavascriptExecutor) driver;

        for (UiElementSpec spec : specs) {
            boolean visible = isAnyDisplayed(spec.anyOf());
            if (!visible) {
                // one more pass after scrolling to each candidate's presence
                for (By locator : spec.anyOf()) {
                    List<WebElement> found = driver.findElements(locator);
                    for (WebElement element : found) {
                        try {
                            js.executeScript("arguments[0].scrollIntoView({block:'center'});", element);
                            if (element.isDisplayed()) {
                                visible = true;
                                break;
                            }
                        } catch (Exception ignored) {
                            // continue
                        }
                    }
                    if (visible) {
                        break;
                    }
                }
            }
            if (visible) {
                LOG.info("UI element OK [{}] {}", pageName, spec.name());
                continue;
            }
            if (spec.required()) {
                missingRequired.add(spec.name());
                soft.assertTrue(false, pageName + " missing required element: " + spec.name());
            } else {
                missingOptional.add(spec.name());
                LOG.warn("UI element optional-absent [{}] {}", pageName, spec.name());
            }
        }

        LOG.info("Element coverage [{}] required-missing={} optional-absent={}",
                pageName, missingRequired.size(), missingOptional.size());
        soft.assertAll();
    }

    public static boolean isAnyDisplayed(List<By> locators) {
        WebDriver driver = DriverManager.getDriver();
        for (By locator : locators) {
            if (isDisplayedNow(driver, locator)) {
                return true;
            }
        }
        return false;
    }

    public static boolean isDisplayedNow(WebDriver driver, By locator) {
        try {
            List<WebElement> found = driver.findElements(locator);
            for (WebElement element : found) {
                try {
                    if (element.isDisplayed()) {
                        return true;
                    }
                } catch (Exception ignored) {
                    // stale / detached — try next match
                }
            }
        } catch (Exception ignored) {
            return false;
        }
        return false;
    }

    private static void scrollThroughPage(JavascriptExecutor js) {
        try {
            Object heightObj = js.executeScript(
                    "return Math.max(document.body.scrollHeight, document.documentElement.scrollHeight);");
            long height = heightObj instanceof Number ? ((Number) heightObj).longValue() : 2000L;
            for (long y = 0; y <= height; y += 500) {
                js.executeScript("window.scrollTo(0, arguments[0]);", y);
            }
            js.executeScript("window.scrollTo(0, 0);");
        } catch (Exception ex) {
            LOG.debug("scrollThroughPage: {}", ex.getMessage());
        }
    }
}
