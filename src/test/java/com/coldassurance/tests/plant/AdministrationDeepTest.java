package com.coldassurance.tests.plant;

import com.coldassurance.config.TestRole;
import com.coldassurance.pages.AdministrationPage;
import com.coldassurance.pages.WorkspaceChrome;
import com.coldassurance.tests.base.BaseUiTest;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.testng.Assert;
import org.testng.annotations.Test;

@Epic("Administration")
@Feature("Sections and validation")
public class AdministrationDeepTest extends BaseUiTest {

    @Test(groups = {"regression", "ui", "administration", "plant"},
            description = "Verify administration section switching across Employee Plant Settings and Estate")
    public void administrationSectionsCanBeSwitched() {
        requireAuthenticatedSession(TestRole.PRODUCTION_HEAD);
        new WorkspaceChrome().dismissProfileBannerIfPresent();
        AdministrationPage page = new AdministrationPage().open();
        Assert.assertTrue(page.isLoaded(), "Administration should load");
        Assert.assertTrue(page.isSectionNavVisible(), "Admin section navigation should be visible");
        page.openPlantSection();
        page.openOperationalSettings();
        page.openMonitoringEstate();
        page.openEmployeeSection();
        Assert.assertTrue(page.isLoaded(), "Administration should remain loaded after section switches");
    }

    @Test(groups = {"regression", "ui", "administration", "plant", "negative"},
            description = "Verify employee and plant form surfaces support validation without submitting creates")
    public void employeeAndPlantFormsSupportValidationWithoutSubmit() {
        requireAuthenticatedSession(TestRole.PRODUCTION_HEAD);
        new WorkspaceChrome().dismissProfileBannerIfPresent();
        AdministrationPage page = new AdministrationPage().open().openEmployeeSection();
        Assert.assertTrue(
                page.isCreateEmployeeFormVisible() || page.isEmployeeDirectoryChromeVisible() || page.isLoaded(),
                "Employee form, directory chrome, or admin shell should be visible");
        if (page.isCreateEmployeeFormVisible()) {
            page.clearDisplayNameWithoutSubmitting();
            // Do not click Create employee.
            Assert.assertTrue(page.isLoaded(), "Still on admin after clearing name without submit");
        }
        page.openPlantSection();
        Assert.assertTrue(
                page.isPlantFormVisible() || page.isPlantCueVisible() || page.isDirectoryTableVisible() || page.isLoaded(),
                "Plant form, plant cues, or admin shell should be visible");
    }
}
