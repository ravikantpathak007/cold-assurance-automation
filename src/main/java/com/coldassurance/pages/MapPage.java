package com.coldassurance.pages;

import com.coldassurance.constants.FrameworkEnums.AppRoute;
import org.openqa.selenium.By;

/**
 * Map module — SPA path {@code #/map}.
 */
public class MapPage extends WorkspacePage {

    private static final By HEADING = By.xpath(
            "//h2[normalize-space()='Map'] | //h1[contains(normalize-space(.),'Map')]");
    private static final By MAP_REGION =
            By.cssSelector("div.fleet-google-map[role='region'], [aria-label='Fleet GPS map'], [aria-label='Google map of telemetry GPS positions']");
    private static final By STREET = By.xpath("//button[normalize-space()='Street map' or normalize-space()='Street' or normalize-space()='Map']");
    private static final By SATELLITE = By.xpath("//button[normalize-space()='Satellite']");
    private static final By TRAFFIC = By.xpath("//button[normalize-space()='Traffic']");
    private static final By FIT_FLEET = By.xpath("//button[normalize-space()='Fit fleet']");
    private static final By SHOW_ROUTE = By.xpath("//button[normalize-space()='Show route']");
    private static final By REFRESH_ROUTE = By.xpath("//button[normalize-space()='Refresh route']");
    private static final By CLEAR_ROUTE = By.xpath("//button[normalize-space()='Clear route']");
    private static final By VEHICLE_SELECT = By.xpath("//select[contains(.,'Vehicle') or preceding::label[contains(.,'Vehicle')]] | //select[@aria-label='Vehicle']");
    private static final By DESTINATION_SELECT = By.xpath("//select[contains(.,'Destination') or preceding::label[contains(.,'Destination')]]");
    private static final By SITE_INVENTORY =
            By.cssSelector(".map-site-inventory[aria-label='Site inventory'], [aria-label='Site inventory']");
    private static final By SITE_INVENTORY_BUTTON =
            By.xpath("//button[starts-with(@aria-label,'View inventory') or starts-with(normalize-space(.),'View ')]");

    @Override
    public String expectedHashFragment() {
        return AppRoute.MAP.path();
    }

    @Override
    public String moduleDisplayName() {
        return AppRoute.MAP.displayName();
    }

    public MapPage open() {
        openModule();
        waitForApplicationShell();
        return this;
    }

    public boolean isLoaded() {
        return hashMatchesExpected()
                && (isDisplayed(HEADING) || isDisplayed(MAP_REGION) || isModuleShellVisible());
    }

    public boolean isMapRegionPresent() {
        return !driver().findElements(MAP_REGION).isEmpty();
    }

    public boolean isStreetControlVisible() {
        return isDisplayed(STREET);
    }

    public boolean isSatelliteControlVisible() {
        return isDisplayed(SATELLITE);
    }

    public boolean isTrafficControlVisible() {
        return isDisplayed(TRAFFIC);
    }

    public boolean isFitFleetVisible() {
        return isDisplayed(FIT_FLEET);
    }

    public MapPage clickSatellite() {
        click(SATELLITE);
        return this;
    }

    public MapPage clickTraffic() {
        click(TRAFFIC);
        return this;
    }

    public MapPage clickFitFleet() {
        if (findVisible(FIT_FLEET).isEnabled()) {
            click(FIT_FLEET);
        }
        return this;
    }

    public boolean isShowRouteVisible() {
        return isDisplayed(SHOW_ROUTE);
    }

    public boolean isRouteControlsPresent() {
        return isDisplayed(SHOW_ROUTE) || isDisplayed(REFRESH_ROUTE) || isDisplayed(CLEAR_ROUTE);
    }

    public boolean isShowRouteDisabledWhenNoSelection() {
        if (!isDisplayed(SHOW_ROUTE)) {
            return false;
        }
        String disabled = findVisible(SHOW_ROUTE).getAttribute("disabled");
        return disabled != null;
    }

    public boolean isVehicleSelectVisible() {
        return isDisplayed(VEHICLE_SELECT)
                || !driver().findElements(By.xpath("//*[contains(normalize-space(.),'Vehicle')]")).isEmpty();
    }

    public boolean isDestinationSelectVisible() {
        return isDisplayed(DESTINATION_SELECT)
                || !driver().findElements(By.xpath("//*[contains(normalize-space(.),'Destination site')]")).isEmpty();
    }

    public boolean isSiteInventoryVisible() {
        return isDisplayed(SITE_INVENTORY) || !driver().findElements(SITE_INVENTORY_BUTTON).isEmpty();
    }

    public int siteInventoryLinkCount() {
        return driver().findElements(SITE_INVENTORY_BUTTON).size();
    }
}
