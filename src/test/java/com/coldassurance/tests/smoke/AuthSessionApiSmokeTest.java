package com.coldassurance.tests.smoke;

import com.coldassurance.api.ApiClient;
import com.coldassurance.api.AuthManager;
import com.coldassurance.api.ResponseValidator;
import com.coldassurance.reporting.ReportContext;
import com.coldassurance.utils.LoggerUtil;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import io.restassured.response.Response;
import org.apache.logging.log4j.Logger;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

/**
 * API smoke tests against confirmed QA endpoints only.
 */
@Epic("API Smoke")
@Feature("Auth session")
public class AuthSessionApiSmokeTest {

    private static final Logger LOG = LoggerUtil.getLogger(AuthSessionApiSmokeTest.class);

    @BeforeClass(alwaysRun = true)
    public void setUp() {
        ReportContext.attachEnvironmentInfo();
        AuthManager.logAuthMode();
    }

    @Test(groups = {"bvt", "regression", "smoke", "api"},
            description = "Verify the auth session endpoint returns the Cognito gateway authentication state")
    @Story("GET /auth/session health")
    @Description("Verified live on QA: returns 200 JSON describing Cognito gateway auth state.")
    public void authSessionEndpointReturnsGatewayState() {
        Response response = ApiClient.getAuthSession();

        ResponseValidator.assertStatus(response, 200);
        ResponseValidator.assertJsonContentType(response);
        String requestId = ResponseValidator.requireRequestId(response);
        ResponseValidator.assertResponseTimeUnder(response, 10_000);
        ResponseValidator.assertJsonSchema(response, "schemas/auth-session.schema.json");

        Boolean authenticated = response.jsonPath().getBoolean("authenticated");
        String authMode = response.jsonPath().getString("authMode");
        Boolean idpConfigured = response.jsonPath().getBoolean("idpConfigured");
        String idp = response.jsonPath().getString("idp");

        Assert.assertNotNull(authenticated, "authenticated field missing");
        Assert.assertEquals(authMode, "requireAuth", "Unexpected authMode");
        Assert.assertTrue(Boolean.TRUE.equals(idpConfigured), "idpConfigured should be true on QA");
        Assert.assertEquals(idp, "cognito", "QA IdP should be cognito as observed");

        LOG.info("GET /auth/session OK | authenticated={} idp={} x-request-id={}",
                authenticated, idp, requestId);
    }

    @Test(groups = {"bvt", "regression", "smoke", "api"},
            description = "Verify the me profile API requires authentication for anonymous callers")
    @Story("GET /api/v1/me/profile requires authentication")
    @Description("Anonymous callers receive 401. Bearer-authenticated callers require CA_AUTH_TOKEN.")
    public void meProfileRequiresAuthentication() {
        if (AuthManager.hasBearerToken()) {
            Response response = ApiClient.getMyProfile();
            ResponseValidator.assertStatus(response, 200);
            ResponseValidator.assertJsonContentType(response);
            return;
        }

        Response response = ApiClient.getMyProfile();
        ResponseValidator.assertStatus(response, 401);
        LOG.info("Anonymous GET /api/v1/me/profile correctly returned 401");
    }

    @Test(groups = {"regression", "api"},
            description = "Verify the authenticated profile API succeeds when a bearer token is configured")
    @Story("Authenticated profile when token present")
    public void authenticatedProfileWhenTokenConfigured() {
        if (!AuthManager.hasBearerToken()) {
            throw new SkipException("CA_AUTH_TOKEN not set — API bearer profile check skipped. "
                    + "Interactive Cognito credentials alone are not used for REST Assured.");
        }
        Response response = ApiClient.getMyProfile();
        ResponseValidator.assertStatus(response, 200);
    }
}
