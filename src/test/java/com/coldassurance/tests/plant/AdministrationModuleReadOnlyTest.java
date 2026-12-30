package com.coldassurance.tests.plant;

import com.coldassurance.config.TestRole;
import com.coldassurance.pages.AdministrationPage;
import com.coldassurance.tests.base.BaseUiTest;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.testng.Assert;
import org.testng.annotations.Test;

@Epic("Administration")
@Feature("Setup read-only")
public class AdministrationModuleReadOnlyTest extends BaseUiTest {

    @Test(groups = {"regression", "ui", "administration", "plant"},
            description = "Verify administration setup shows people, plant, policy, or estate cues")
    public void administrationShowsPeoplePlantPolicyOrEstateCues() {
        requireAuthenticatedSession(TestRole.PRODUCTION_HEAD);
        AdministrationPage page = new AdministrationPage().open();
        Assert.assertTrue(page.isLoaded(), "Administration page should load");
        Assert.assertTrue(
                page.isPeopleCueVisible()
                        || page.isPlantCueVisible()
                        || page.isPoliciesCueVisible()
                        || page.isEstateCueVisible()
                        || page.isDirectoryTableVisible(),
                "Expected People, Plant, Policies, Estate cues, or a directory table");
    }
}
