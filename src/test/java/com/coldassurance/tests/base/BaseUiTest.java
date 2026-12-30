package com.coldassurance.tests.base;

import com.coldassurance.config.AuthSession;
import com.coldassurance.config.EnvironmentConfig;
import com.coldassurance.config.TestRole;
import com.coldassurance.driver.DriverFactory;
import com.coldassurance.pages.GatewayLoginFlow;
import com.coldassurance.reporting.ReportContext;
import com.coldassurance.utils.LoggerUtil;
import org.apache.logging.log4j.Logger;
import org.testng.SkipException;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

/**
 * UI test lifecycle: create WebDriver before each test, quit after.
 */
public abstract class BaseUiTest {

    protected final Logger log = LoggerUtil.getLogger(getClass());
    protected EnvironmentConfig environmentConfig;
    protected AuthSession authSession;

    @BeforeMethod(alwaysRun = true)
    public void setUpDriver() {
        environmentConfig = EnvironmentConfig.get();
        authSession = AuthSession.current();
        DriverFactory.createDriver(environmentConfig);
        ReportContext.attachEnvironmentInfo();
        log.info("UI test driver ready | env={} browser={}",
                environmentConfig.environment(), environmentConfig.browser());
    }

    @AfterMethod(alwaysRun = true)
    public void tearDownDriver() {
        DriverFactory.quitDriver();
    }

    /**
     * Ensures Cognito credentials (or token) exist, then performs interactive gateway login.
     */
    protected void requireAuthenticatedSession() {
        requireAuthenticatedSession(TestRole.PRODUCTION_HEAD);
    }

    protected void requireAuthenticatedSession(TestRole role) {
        if (!authSession.hasInteractiveCredentials(role) && !environmentConfig.hasAuthToken()) {
            throw new SkipException(authSession.skipReason());
        }
        if (!authSession.hasInteractiveCredentials(role)) {
            throw new SkipException(
                    "Interactive Cognito credentials missing for " + role + ". "
                            + authSession.skipReason());
        }
        new GatewayLoginFlow().signInAs(role);
    }
}
