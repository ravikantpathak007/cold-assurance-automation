package com.coldassurance.pages;

import com.coldassurance.constants.FrameworkEnums.AppRoute;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

import java.util.List;

/**
 * Maintenance & Energy module — SPA path {@code #/reliability}.
 */
public class MaintenancePage extends WorkspacePage {

    private static final By HEADING = By.xpath(
            "//h2[contains(normalize-space(.),'Maintenance') or contains(normalize-space(.),'Energy')]");
    private static final By EQUIPMENT_SELECT =
            By.xpath("//select[contains(.,'reefer') or contains(.,'FW-') or contains(.,'QA-RT')]");
    private static final By SCOPE_SELECT =
            By.xpath("//select[contains(.,'Selected equipment') or contains(.,'All equipment')]");
    private static final By SENSOR_DETAILS =
            By.xpath("//button[normalize-space()='Sensor details'] | //a[normalize-space()='Sensor details']");
    private static final By CONSUMPTION =
            By.xpath("//*[contains(normalize-space(.),'Consumption') or contains(normalize-space(.),'Energy')]");
    private static final By REFRESH =
            By.xpath("//button[normalize-space()='Refresh' or @aria-label='Refresh data']");

    @Override
    public String expectedHashFragment() {
        return AppRoute.MAINTENANCE.path();
    }

    @Override
    public String moduleDisplayName() {
        return AppRoute.MAINTENANCE.displayName();
    }

    public MaintenancePage open() {
        openModule();
        waitForApplicationShell();
        return this;
    }

    public boolean isLoaded() {
        return hashMatchesExpected()
                && (isDisplayed(HEADING)
                || isEquipmentSelectVisible()
                || isScopeSelectVisible()
                || isModuleShellVisible());
    }

    public boolean isEquipmentSelectVisible() {
        return isDisplayed(EQUIPMENT_SELECT) || findSelectContaining("reefer") != null;
    }

    public boolean isScopeSelectVisible() {
        return isDisplayed(SCOPE_SELECT) || findSelectContaining("All equipment") != null;
    }

    public MaintenancePage selectScopeContaining(String text) {
        WebElement select = isDisplayed(SCOPE_SELECT) ? findVisible(SCOPE_SELECT) : findSelectContaining(text);
        if (select == null) {
            throw new IllegalStateException("Scope select not found");
        }
        for (WebElement option : select.findElements(By.tagName("option"))) {
            if (option.getText() != null && option.getText().contains(text)) {
                option.click();
                waitForApplicationShell();
                return this;
            }
        }
        throw new IllegalStateException("No scope option containing " + text);
    }

    public boolean isSensorDetailsVisible() {
        return isDisplayed(SENSOR_DETAILS);
    }

    public MaintenancePage openSensorDetails() {
        click(SENSOR_DETAILS);
        waitForApplicationShell();
        return this;
    }

    public boolean isConsumptionCueVisible() {
        return !driver().findElements(CONSUMPTION).isEmpty();
    }

    public boolean isRefreshVisible() {
        return isDisplayed(REFRESH);
    }

    public boolean isEquipmentScopeVisible() {
        return isEquipmentSelectVisible() || isScopeSelectVisible()
                || !driver().findElements(By.xpath("//*[contains(.,'Equipment')]")).isEmpty();
    }

    private WebElement findSelectContaining(String text) {
        List<WebElement> selects = driver().findElements(By.tagName("select"));
        for (WebElement select : selects) {
            try {
                if (select.isDisplayed() && select.getText() != null && select.getText().contains(text)) {
                    return select;
                }
            } catch (Exception ignored) {
                // continue
            }
        }
        return null;
    }
}
