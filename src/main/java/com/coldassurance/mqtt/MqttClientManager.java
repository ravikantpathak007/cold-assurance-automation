package com.coldassurance.mqtt;

import com.coldassurance.config.ConfigReader;
import com.coldassurance.config.EnvironmentConfig;
import com.coldassurance.constants.FrameworkEnums.ConfigKey;
import com.coldassurance.utils.LoggerUtil;
import org.apache.logging.log4j.Logger;
import org.eclipse.paho.client.mqttv3.MqttClient;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.eclipse.paho.client.mqttv3.MqttException;
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence;

/**
 * Eclipse Paho connection lifecycle.
 * <p>
 * <b>Safety:</b> Do not connect to the shared QA broker until development confirms
 * an approved isolated broker URL, credentials, topics, and test-data isolation.
 */
public final class MqttClientManager implements AutoCloseable {

    private static final Logger LOG = LoggerUtil.getLogger(MqttClientManager.class);

    private final MqttClient client;

    private MqttClientManager(MqttClient client) {
        this.client = client;
    }

    public static MqttClientManager connectToApprovedBroker() throws MqttException {
        EnvironmentConfig env = EnvironmentConfig.get();
        String brokerUrl = env.mqttBrokerUrl();
        if (brokerUrl == null || brokerUrl.isBlank()) {
            throw new IllegalStateException(
                    "MQTT broker URL is not configured. Set mqtt.broker.url / CA_MQTT_BROKER_URL "
                            + "to an approved isolated test broker only.");
        }
        if (brokerUrl.toLowerCase().contains("kadellabs") || brokerUrl.toLowerCase().contains("coldchain-qa")) {
            throw new IllegalStateException(
                    "Refusing to connect to shared QA MQTT host '" + brokerUrl
                            + "'. Use an approved isolated test broker.");
        }

        ConfigReader config = ConfigReader.getInstance();
        String clientId = config.get("mqtt.client.id.prefix", "ca-qa-automation")
                + "-" + System.currentTimeMillis();
        int connectionTimeout = config.getInt("mqtt.connection.timeout.seconds", 30);
        int keepAlive = config.getInt("mqtt.keep.alive.seconds", 60);

        MqttConnectOptions options = new MqttConnectOptions();
        options.setAutomaticReconnect(true);
        options.setCleanSession(true);
        options.setConnectionTimeout(connectionTimeout);
        options.setKeepAliveInterval(keepAlive);

        config.getOptional("mqtt.username").ifPresent(options::setUserName);
        config.getOptional(ConfigKey.MQTT_PASSWORD.key())
                .ifPresent(password -> options.setPassword(password.toCharArray()));

        LOG.info("Connecting MQTT clientId={} broker={}", clientId, brokerUrl);
        MqttClient client = new MqttClient(brokerUrl, clientId, new MemoryPersistence());
        client.connect(options);
        return new MqttClientManager(client);
    }

    public MqttClient client() {
        return client;
    }

    public boolean isConnected() {
        return client != null && client.isConnected();
    }

    @Override
    public void close() {
        if (client == null) {
            return;
        }
        try {
            if (client.isConnected()) {
                client.disconnect();
            }
            client.close();
            LOG.info("MQTT client disconnected");
        } catch (MqttException ex) {
            LOG.warn("MQTT disconnect error: {}", ex.getMessage());
        }
    }
}
