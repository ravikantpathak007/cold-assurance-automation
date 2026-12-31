package com.coldassurance.pages;

import com.coldassurance.constants.FrameworkEnums.AppRoute;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.Select;

/**
 * Alarms module — SPA path {@code #/incidents}.
 * Read-only helpers only; never click Save on shared QA.
 */
public class AlarmsPage extends WorkspacePage {

    private static final By HEADING = By.xpath(
            "//h2[normalize-space()='Alarms'] | //h1[contains(normalize-space(.),'Alarms')]");
    private static final By DEFAULT_POLICY =
            By.cssSelector("section.alert-settings-section[aria-label='Default alert policy']");
    private static final By DEFAULT_POLICY_HEADING =
            By.xpath("//h3[normalize-space()='Default alert policy']");
    private static final By TEMP_THRESHOLD =
            By.xpath("//*[contains(normalize-space(.),'Temperature threshold')] | //input[@aria-label='Temperature threshold' or contains(@placeholder,'18')]");
    private static final By SAVE_DEFAULT =
            By.xpath("//button[normalize-space()='Save default policy']");
    private static final By SAVE_APPLY =
            By.xpath("//button[contains(normalize-space(.),'Save & apply')]");
    private static final By WHATSAPP_ENABLE =
            By.xpath("//button[contains(normalize-space(.),'Enable WhatsApp') or contains(normalize-space(.),'WhatsApp')]");
    private static final By WHATSAPP_SAVE =
            By.xpath("//button[normalize-space()='Save WhatsApp configuration']");
    private static final By ROOM_SEARCH =
            By.xpath("//input[@placeholder='Search rooms' or @aria-label='Search rooms' or preceding::label[contains(.,'Search')][1]]");
    private static final By ROOM_FILTER =
            By.xpath("//select[contains(.,'All rooms') or contains(.,'Temperature on') or contains(.,'Custom overrides')]");
    private static final By ACTIVE_ALERTS =
            By.xpath("//*[contains(normalize-space(.),'Active alerts')]");
    private static final By UNACK_ONLY =
            By.xpath("//*[contains(normalize-space(.),'Unacknowledged only')]");
    private static final By CASE_STATE_FILTER =
            By.xpath("//select[contains(.,'All states') or contains(.,'investigating') or contains(.,'awaiting review')]");
    private static final By ALERT_TABLE =
            By.cssSelector("table.investigations-alert-table, table.asset-table.investigations-alert-table");
    private static final By COLD_STORAGE =
            By.xpath("//*[contains(normalize-space(.),'Cold storage') or contains(normalize-space(.),'Cold-storage')]");

    @Override
    public String expectedHashFragment() {
        return AppRoute.ALARMS.path();
    }

    @Override
    public String moduleDisplayName() {
        return AppRoute.ALARMS.displayName();
    }

    public AlarmsPage open() {
        openModule();
        waitForApplicationShell();
        return this;
    }

    public boolean isLoaded() {
        return hashMatchesExpected()
                && (isDisplayed(HEADING)
                || isDisplayed(DEFAULT_POLICY)
                || isDisplayed(DEFAULT_POLICY_HEADING)
                || isModuleShellVisible());
    }

    public boolean isDefaultAlertPolicyVisible() {
        return isDisplayed(DEFAULT_POLICY) || isDisplayed(DEFAULT_POLICY_HEADING);
    }

    public boolean isTemperatureThresholdVisible() {
        return isDisplayed(TEMP_THRESHOLD)
                || !driver().findElements(By.xpath("//*[contains(.,'Temperature threshold')]")).isEmpty();
    }

    public boolean isSaveDefaultPolicyVisible() {
        return isDisplayed(SAVE_DEFAULT);
    }

    public boolean isSaveApplyVisible() {
        return isDisplayed(SAVE_APPLY);
    }

    public boolean isWhatsAppSectionCueVisible() {
        return isDisplayed(WHATSAPP_ENABLE)
                || isDisplayed(WHATSAPP_SAVE)
                || !driver().findElements(By.xpath("//*[contains(normalize-space(.),'WhatsApp')]")).isEmpty();
    }

    public boolean isRoomSearchOrFilterVisible() {
        return isDisplayed(ROOM_SEARCH) || isDisplayed(ROOM_FILTER)
                || !driver().findElements(By.xpath("//*[contains(.,'Cold-storage rooms') or contains(.,'Search rooms')]")).isEmpty();
    }

    public boolean isActiveAlertsSectionVisible() {
        return isDisplayed(ACTIVE_ALERTS) || isDisplayed(UNACK_ONLY) || isDisplayed(ALERT_TABLE);
    }

    public boolean isCaseStateFilterVisible() {
        return isDisplayed(CASE_STATE_FILTER);
    }

    public AlarmsPage selectCaseStateContaining(String text) {
        Select select = new Select(findVisible(CASE_STATE_FILTER));
        for (var option : select.getOptions()) {
            if (option.getText() != null && option.getText().toLowerCase().contains(text.toLowerCase())) {
                option.click();
                waitForApplicationShell();
                return this;
            }
        }
        throw new IllegalStateException("No case state option containing: " + text);
    }

    public String selectedCaseState() {
        return new Select(findVisible(CASE_STATE_FILTER)).getFirstSelectedOption().getText().trim();
    }

    public boolean isAlertTableVisible() {
        return isDisplayed(ALERT_TABLE);
    }

    public boolean isColdStorageCueVisible() {
        return !driver().findElements(COLD_STORAGE).isEmpty();
    }

    public boolean hasReadOnlyPolicySurface() {
        return isDefaultAlertPolicyVisible()
                || isTemperatureThresholdVisible()
                || isWhatsAppSectionCueVisible()
                || isRoomSearchOrFilterVisible()
                || isActiveAlertsSectionVisible()
                || isCaseStateFilterVisible();
    }
}
