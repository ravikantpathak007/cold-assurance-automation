package com.coldassurance.tests.authentication;

import com.coldassurance.config.TestRole;
import com.coldassurance.pages.ProfilePage;
import com.coldassurance.pages.WorkspaceChrome;
import com.coldassurance.tests.base.BaseUiTest;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.testng.Assert;
import org.testng.annotations.Test;

@Epic("Authentication")
@Feature("My profile")
public class ProfilePageTest extends BaseUiTest {

    @Test(groups = {"regression", "ui", "authentication"},
            description = "Verify My profile exposes editable fields and Save without requiring a save")
    public void profilePageShowsEditableFieldsWithoutSaving() {
        requireAuthenticatedSession(TestRole.PRODUCTION_HEAD);
        new WorkspaceChrome().dismissProfileBannerIfPresent().openMyProfile();
        ProfilePage profile = new ProfilePage();
        if (!profile.isLoaded()) {
            profile.open();
        }
        Assert.assertTrue(profile.isLoaded(), "My profile page should load");
        Assert.assertTrue(profile.hasEditableProfileFields() || profile.isSaveVisible(),
                "Expected editable profile fields or Save changes control");
        profile.clearMobileWithoutSaving();
        Assert.assertTrue(profile.isLoaded(), "Profile should remain loaded after clearing a field without save");
    }
}
