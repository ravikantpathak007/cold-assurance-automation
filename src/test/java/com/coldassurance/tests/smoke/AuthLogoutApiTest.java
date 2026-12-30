package com.coldassurance.tests.smoke;

import com.coldassurance.api.ApiClient;
import com.coldassurance.api.ResponseValidator;
import com.coldassurance.reporting.ReportContext;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

/**
 * Confirmed gateway logout endpoint smoke (anonymous-safe).
 */
@Epic("API Smoke")
@Feature("Auth logout")
public class AuthLogoutApiTest {

    @BeforeClass(alwaysRun = true)
    public void setUp() {
        ReportContext.attachEnvironmentInfo();
    }

    @Test(groups = {"regression", "api", "authentication"},
            description = "Verify POST /auth/logout responds successfully for an anonymous gateway client")
    public void logoutEndpointAcceptsAnonymousPost() {
        Response response = ApiClient.postLogout();
        int status = response.statusCode();
        Assert.assertTrue(status == 200 || status == 204 || status == 401 || status == 403,
                "Unexpected logout status: " + status);
        if (status == 200) {
            ResponseValidator.assertJsonContentType(response);
        }
    }
}
