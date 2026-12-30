package com.coldassurance.mqtt;

import com.coldassurance.utils.LoggerUtil;
import org.apache.logging.log4j.Logger;
import org.eclipse.paho.client.mqttv3.MqttException;
import org.eclipse.paho.client.mqttv3.MqttMessage;

/**
 * Publishes telemetry to an approved isolated broker only.
 */
public final class MqttPublisher {

    private static final Logger LOG = LoggerUtil.getLogger(MqttPublisher.class);

    private final MqttClientManager manager;

    public MqttPublisher(MqttClientManager manager) {
        this.manager = manager;
    }

    public void publish(TelemetryMessage message) throws MqttException {
        if (!manager.isConnected()) {
            throw new IllegalStateException("MQTT client is not connected");
        }
        MqttMessage mqttMessage = new MqttMessage(message.payloadBytes());
        mqttMessage.setQos(message.qos());
        LOG.info("Publishing correlationId={} topic={} qos={}",
                message.correlationId(), message.topic(), message.qos());
        manager.client().publish(message.topic(), mqttMessage);
    }
}
