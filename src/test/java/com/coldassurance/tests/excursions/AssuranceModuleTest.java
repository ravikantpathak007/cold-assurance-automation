package com.coldassurance.tests.excursions;

import com.coldassurance.config.TestRole;
import com.coldassurance.pages.IncidentsAndQAPage;
import com.coldassurance.tests.base.BaseUiTest;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.testng.Assert;
import org.testng.annotations.Test;

@Epic("Incidents & QA")
@Feature("Assurance scorecard")
public class AssuranceModuleTest extends BaseUiTest {

    @Test(groups = {"regression", "ui", "assurance", "excursions"},
            description = "Verify Incidents and QA shows monitoring status or coverage outcomes")
    public void incidentsAndQaShowsMonitoringStatusOrCoverage() {
        requireAuthenticatedSession(TestRole.PRODUCTION_HEAD);
        IncidentsAndQAPage page = new IncidentsAndQAPage().open();
        Assert.assertTrue(page.isLoaded(), "Incidents & QA page should load");
        Assert.assertTrue(
                page.isMonitoringStatusVisible()
                        || page.isCoverageHeadingVisible()
                        || page.isRetryVisible(),
                "Expected monitoring status, coverage heading, or retry control");
    }
}
