package com.coldassurance.mqtt;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.time.Instant;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * Reusable telemetry envelope.
 * <p>
 * Field names beyond {@code rawPayload} / {@code topic} / correlation metadata are
 * intentionally generic until the MQTT contract is confirmed by development.
 * Do not assume Cold Assurance sensor property names.
 */
public final class TelemetryMessage {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private final String topic;
    private final String correlationId;
    private final Instant createdAt;
    private final String rawPayload;
    private final int qos;

    private TelemetryMessage(Builder builder) {
        this.topic = builder.topic;
        this.correlationId = builder.correlationId;
        this.createdAt = builder.createdAt;
        this.rawPayload = builder.rawPayload;
        this.qos = builder.qos;
    }

    public String topic() {
        return topic;
    }

    public String correlationId() {
        return correlationId;
    }

    public Instant createdAt() {
        return createdAt;
    }

    public String rawPayload() {
        return rawPayload;
    }

    public int qos() {
        return qos;
    }

    public Optional<JsonNode> asJson() {
        try {
            return Optional.ofNullable(MAPPER.readTree(rawPayload));
        } catch (Exception ex) {
            return Optional.empty();
        }
    }

    public byte[] payloadBytes() {
        return rawPayload == null ? new byte[0] : rawPayload.getBytes(java.nio.charset.StandardCharsets.UTF_8);
    }

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private String topic = "";
        private String correlationId = UUID.randomUUID().toString();
        private Instant createdAt = Instant.now();
        private String rawPayload = "{}";
        private int qos = 1;

        public Builder topic(String topic) {
            this.topic = topic;
            return this;
        }

        public Builder correlationId(String correlationId) {
            this.correlationId = correlationId;
            return this;
        }

        public Builder createdAt(Instant createdAt) {
            this.createdAt = createdAt;
            return this;
        }

        public Builder rawPayload(String rawPayload) {
            this.rawPayload = rawPayload;
            return this;
        }

        public Builder qos(int qos) {
            this.qos = qos;
            return this;
        }

        public TelemetryMessage build() {
            Objects.requireNonNull(topic, "topic");
            Objects.requireNonNull(rawPayload, "rawPayload");
            return new TelemetryMessage(this);
        }
    }
}
