package com.coldassurance.mqtt;

import com.coldassurance.utils.LoggerUtil;
import org.apache.logging.log4j.Logger;
import org.eclipse.paho.client.mqttv3.IMqttMessageListener;
import org.eclipse.paho.client.mqttv3.MqttException;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Optional;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;

/**
 * Subscribes and waits for correlated telemetry messages with timeout.
 */
public final class MqttSubscriber {

    private static final Logger LOG = LoggerUtil.getLogger(MqttSubscriber.class);

    private final MqttClientManager manager;
    private final BlockingQueue<TelemetryMessage> inbox = new ArrayBlockingQueue<>(100);

    public MqttSubscriber(MqttClientManager manager) {
        this.manager = manager;
    }

    public void subscribe(String topic, int qos) throws MqttException {
        LOG.info("Subscribing topic={} qos={}", topic, qos);
        IMqttMessageListener listener = (t, msg) -> {
            String payload = new String(msg.getPayload(), StandardCharsets.UTF_8);
            TelemetryMessage telemetry = TelemetryMessage.builder()
                    .topic(t)
                    .rawPayload(payload)
                    .qos(msg.getQos())
                    .build();
            if (!inbox.offer(telemetry)) {
                LOG.warn("MQTT inbox full; dropping message on topic {}", t);
            }
        };
        manager.client().subscribe(topic, qos, listener);
    }

    public Optional<TelemetryMessage> awaitMessage(Duration timeout) throws InterruptedException {
        TelemetryMessage message = inbox.poll(timeout.toMillis(), TimeUnit.MILLISECONDS);
        return Optional.ofNullable(message);
    }

    public Optional<TelemetryMessage> awaitCorrelation(String correlationId, Duration timeout)
            throws InterruptedException {
        long deadline = System.nanoTime() + timeout.toNanos();
        while (System.nanoTime() < deadline) {
            long remainingMs = Math.max(1, (deadline - System.nanoTime()) / 1_000_000L);
            TelemetryMessage message = inbox.poll(remainingMs, TimeUnit.MILLISECONDS);
            if (message == null) {
                break;
            }
            if (correlationId.equals(message.correlationId())
                    || message.rawPayload().contains(correlationId)) {
                return Optional.of(message);
            }
        }
        return Optional.empty();
    }
}
