package com.coldassurance.pages;

import com.coldassurance.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.time.Duration;

/**
 * Amazon Cognito hosted UI for Cold Assurance QA.
 * Host observed: {@code kl-coldchain-qa-web.auth.us-east-1.amazoncognito.com}
 * <p>
 * Flow: Username → Next → Password → submit → redirect to {@code /auth/callback}.
 */
public class CognitoLoginPage extends BasePage {

    private static final By USERNAME_INPUT = By.cssSelector("input[name='username']");
    private static final By PASSWORD_INPUT = By.cssSelector("input[name='password']");
    private static final By PRIMARY_SUBMIT = By.cssSelector("form#primary-form button[type='submit']");
    private static final By ANY_SUBMIT = By.cssSelector("button[type='submit']");

    public boolean isOnCognitoHost() {
        String url = currentUrl();
        return url != null && url.contains("amazoncognito.com");
    }

    public CognitoLoginPage waitUntilVisible(Duration timeout) {
        WaitUtils.waitFor(timeout).until(ExpectedConditions.or(
                ExpectedConditions.visibilityOfElementLocated(USERNAME_INPUT),
                ExpectedConditions.visibilityOfElementLocated(PASSWORD_INPUT)
        ));
        return this;
    }

    public CognitoLoginPage enterUsername(String username) {
        WaitUtils.visible(USERNAME_INPUT).clear();
        WaitUtils.visible(USERNAME_INPUT).sendKeys(username);
        return this;
    }

    public CognitoLoginPage clickNext() {
        clickSubmit();
        return this;
    }

    public CognitoLoginPage enterPassword(String password) {
        WaitUtils.visible(PASSWORD_INPUT).clear();
        WaitUtils.visible(PASSWORD_INPUT).sendKeys(password);
        return this;
    }

    public CognitoLoginPage submitPassword() {
        clickSubmit();
        return this;
    }

    public void signIn(String username, String password) {
        log.info("Completing Cognito hosted UI sign-in for user '{}'", username);
        waitUntilVisible(Duration.ofSeconds(config.explicitWaitSeconds()));
        enterUsername(username);
        clickNext();
        WaitUtils.visible(PASSWORD_INPUT);
        enterPassword(password);
        submitPassword();
    }

    private void clickSubmit() {
        if (!driver().findElements(PRIMARY_SUBMIT).isEmpty()) {
            WaitUtils.clickable(PRIMARY_SUBMIT).click();
        } else {
            WaitUtils.clickable(ANY_SUBMIT).click();
        }
    }
}
