package com.coldassurance.tests.telemetry;

import com.coldassurance.config.EnvironmentConfig;
import com.coldassurance.mqtt.MqttClientManager;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.Test;

/**
 * Ensures MQTT automation cannot target the shared QA broker by default.
 */
@Epic("MQTT Foundation")
@Feature("Safety guards")
public class MqttSafetyGuardTest {

    @Test(groups = {"regression", "mqtt", "smoke"},
            description = "Verify MQTT connect refuses when an approved broker is not configured")
    @Description("Without an approved isolated broker URL, MQTT connect must refuse to run.")
    public void mqttConnectRefusesWhenBrokerNotConfigured() {
        String broker = EnvironmentConfig.get().mqttBrokerUrl();
        if (broker != null && !broker.isBlank()
                && !broker.toLowerCase().contains("kadellabs")
                && !broker.toLowerCase().contains("coldchain-qa")) {
            throw new SkipException(
                    "Isolated MQTT broker is configured (" + broker
                            + "). Safety-refusal test is not applicable; run integration tests separately.");
        }

        try {
            MqttClientManager.connectToApprovedBroker();
            Assert.fail("Expected IllegalStateException when MQTT broker is not approved/configured");
        } catch (IllegalStateException expected) {
            Assert.assertTrue(
                    expected.getMessage().contains("MQTT")
                            || expected.getMessage().contains("broker")
                            || expected.getMessage().contains("Refusing"),
                    "Unexpected message: " + expected.getMessage());
        } catch (Exception unexpected) {
            Assert.fail("Expected IllegalStateException, got: " + unexpected);
        }
    }
}
