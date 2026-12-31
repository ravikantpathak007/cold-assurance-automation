package com.coldassurance.constants;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Central home for framework constants as enums.
 * <p>
 * Prefer these nested enums over scattered {@code public static final String} fields.
 * Auth Cognito roles remain in {@link com.coldassurance.config.TestRole}.
 * Sensitive values must never be placed here — resolve via config / secrets.
 */
public final class FrameworkEnums {

    private FrameworkEnums() {
    }

    /** Project metadata and config resource naming. */
    public enum Project {
        NAME("Cold Assurance QA Automation"),
        DEFAULT_ENVIRONMENT("qa"),
        CONFIG_RESOURCE_DIR("config/"),
        PROPERTIES_EXTENSION(".properties"),
        ENV_VAR_PREFIX("CA_");

        private final String value;

        Project(String value) {
            this.value = value;
        }

        public String value() {
            return value;
        }
    }

    /** Non-sensitive property / system / env keys. */
    public enum ConfigKey {
        ENVIRONMENT("environment"),
        BASE_URL("base.url"),
        BROWSER("browser"),
        HEADLESS("headless"),
        IMPLICIT_WAIT("implicit.wait"),
        EXPLICIT_WAIT("explicit.wait"),
        PAGE_LOAD_TIMEOUT("page.load.timeout"),
        API_BASE_URI("api.base.uri"),
        MQTT_BROKER_URL("mqtt.broker.url"),
        DB_PASSWORD("db.password"),
        MQTT_PASSWORD("mqtt.password"),
        AUTH_TOKEN("auth.token");

        private final String key;

        ConfigKey(String key) {
            this.key = key;
        }

        public String key() {
            return key;
        }
    }

    /** Local artifact directories (relative to project root). */
    public enum ArtifactDir {
        SCREENSHOTS("screenshots"),
        LOGS("logs"),
        REPORTS("reports");

        private final String path;

        ArtifactDir(String path) {
            this.path = path;
        }

        public String path() {
            return path;
        }
    }

    /**
     * Confirmed SPA hash routes from the QA bundle.
     * Update only after re-inspecting the live app — do not invent paths.
     */
    public enum AppRoute {
        TRIAGE_BOARD("/operations", "Triage board"),
        ASSETS("/assets", "Assets"),
        ALARMS("/incidents", "Alarms"),
        INCIDENTS_AND_QA("/assurance", "Incidents & QA"),
        HISTORY("/insights", "History"),
        REPORTS("/insights?section=reports", "Reports"),
        MAINTENANCE("/reliability", "Maintenance"),
        MAP("/map", "Map"),
        ADMINISTRATION("/setup", "Administration"),
        DEVICE_SECURITY("/system", "Device security"),
        TENANT_PREVIEW("/tenant-preview", "Tenant preview"),
        TENANTS("/tenants", "Tenants"),
        PLATFORM_DASHBOARD("/platform/dashboard", "Dashboard"),
        PLATFORM_TENANTS("/platform/tenants", "Tenants list"),
        PLATFORM_CREATE("/platform/create", "Create tenant"),
        PROFILE("/profile", "My profile"),
        ORG_HOME("/platform/dashboard", "Organisation home");

        private final String path;
        private final String displayName;

        AppRoute(String path, String displayName) {
            this.path = path;
            this.displayName = displayName;
        }

        /** SPA path without {@code #} (e.g. {@code /operations}). */
        public String path() {
            return path;
        }

        /** Nav / heading label as shown in the SPA. */
        public String displayName() {
            return displayName;
        }

        /** Hash form for this route (e.g. {@code #/operations}). */
        public String asHash() {
            return asHash(path);
        }

        /**
         * Builds a hash route from a path fragment.
         * Accepts {@code /operations}, {@code operations}, or {@code #/operations}.
         */
        public static String asHash(String path) {
            if (path == null || path.isBlank()) {
                return "#/";
            }
            String normalised = path.trim();
            if (normalised.startsWith("#")) {
                normalised = normalised.substring(1);
            }
            if (!normalised.startsWith("/")) {
                normalised = "/" + normalised;
            }
            return "#" + normalised;
        }
    }

    /**
     * Confirmed API paths observed in the QA SPA / live HTTP checks.
     * Add values only after contract confirmation.
     */
    public enum ApiEndpoint {
        AUTH_SESSION("/auth/session"),
        AUTH_LOGOUT("/auth/logout"),
        ME_PROFILE("/api/v1/me/profile"),
        PLANTS("/api/v1/plants"),
        TENANTS("/api/v1/tenants"),
        TENANT_USERS("/api/v1/tenant-users"),
        ASSURANCE("/api/v1/assurance"),
        NOTIFICATION_READS("/api/notification-reads");

        private final String path;

        ApiEndpoint(String path) {
            this.path = path;
        }

        public String path() {
            return path;
        }
    }

    /** HTTP response headers used in assertions. */
    public enum HttpHeader {
        REQUEST_ID("x-request-id");

        private final String value;

        HttpHeader(String value) {
            this.value = value;
        }

        public String value() {
            return value;
        }
    }

    /** Triage board column titles (aria / visible labels). */
    public enum TriageColumn {
        NEEDS_ACK("Needs acknowledgement"),
        INVESTIGATING("Acknowledged · investigating"),
        AWAITING_REVIEW("Recovered · awaiting review"),
        MONITORING_UNAVAILABLE("Monitoring unavailable"),
        WITHIN_LIMIT("Within limit");

        private final String title;

        TriageColumn(String title) {
            this.title = title;
        }

        public String title() {
            return title;
        }
    }

    /** Reports catalog type labels on Generate &amp; export. */
    public enum ReportType {
        DOOR_OPENINGS("Door openings"),
        POWER_INTERRUPTIONS("Power interruptions"),
        RECURRING_PROBLEMS("Recurring problems"),
        ASSET_COMPLAINT("Asset complaint");

        private final String label;

        ReportType(String label) {
            this.label = label;
        }

        public String label() {
            return label;
        }

        public static List<String> labels() {
            return Arrays.stream(values()).map(ReportType::label).collect(Collectors.toList());
        }
    }
}
