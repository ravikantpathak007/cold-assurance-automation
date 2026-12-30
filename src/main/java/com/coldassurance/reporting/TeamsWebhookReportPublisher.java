package com.coldassurance.reporting;

import com.coldassurance.config.ConfigReader;
import com.coldassurance.config.EnvironmentConfig;
import com.coldassurance.utils.LoggerUtil;
import org.apache.logging.log4j.Logger;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Duration;
import java.util.Optional;

/**
 * Posts a suite summary Adaptive Card to a Microsoft Teams webhook when
 * {@code teams.report.enabled=true}. HTML is copied to a synced share folder;
 * {@code teams.report.share.url.base} is the clickable SharePoint/OneDrive link
 * (folder share links are used as-is).
 */
public final class TeamsWebhookReportPublisher {

    private static final Logger LOG = LoggerUtil.getLogger(TeamsWebhookReportPublisher.class);
    private static final HttpClient HTTP = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(15))
            .build();

    private TeamsWebhookReportPublisher() {
    }

    public static void publishIfEnabled(String suiteName, Path htmlReport, int passed, int failed, int skipped) {
        ConfigReader config = ConfigReader.getInstance();
        if (!config.getBoolean("teams.report.enabled", false)) {
            return;
        }

        String webhookUrl = config.getOptional("teams.webhook.url").orElse("").trim();
        if (webhookUrl.isBlank()) {
            LOG.warn("Teams report enabled but teams.webhook.url is empty — skipping. "
                    + "Add it to local.secrets.properties or set CA_TEAMS_WEBHOOK_URL.");
            return;
        }

        EnvironmentConfig env = EnvironmentConfig.get();
        int total = passed + failed + skipped;
        if (total == 0) {
            LOG.warn("Skipping Teams publish for '{}' — suite recorded 0 results (likely crash/incomplete).",
                    suiteName);
            return;
        }
        String status = failed > 0 ? "FAILED" : (passed > 0 ? "PASSED" : "COMPLETED");
        String title = String.format("%s %s — %s",
                config.get("email.subject.prefix", "[Cold Assurance QA]"), suiteName, status);

        Optional<String> shareLink = publishSharedCopy(htmlReport);
        if (shareLink.isEmpty()) {
            LOG.warn("No shareable HTML link configured. Set teams.report.share.url.base "
                    + "(SharePoint/OneDrive folder share link).");
        }

        String payload = buildSummaryCardPayload(
                title, suiteName, status, passed, failed, skipped,
                env.environment(), env.browser(),
                htmlReport.getFileName().toString(),
                shareLink.orElse(""));

        try {
            HttpRequest request = HttpRequest.newBuilder(URI.create(webhookUrl))
                    .timeout(Duration.ofSeconds(30))
                    .header("Content-Type", "application/json; charset=utf-8")
                    .POST(HttpRequest.BodyPublishers.ofString(payload, StandardCharsets.UTF_8))
                    .build();
            HttpResponse<String> response = HTTP.send(request, HttpResponse.BodyHandlers.ofString());
            int code = response.statusCode();
            if (code >= 200 && code < 300) {
                LOG.info("Suite summary posted to Teams | status={} | htmlLink={}",
                        status, shareLink.orElse("(none)"));
            } else {
                LOG.error("Teams webhook rejected suite report | HTTP {} | body={}", code, truncate(response.body()));
            }
        } catch (Throwable ex) {
            LOG.error("Failed to post suite report to Teams: {}", ex.toString(), ex);
        }
    }

    /**
     * Copies the HTML into the synced share folder and builds a direct file URL:
     * {@code teams.report.share.url.base} + file name (+ {@code ?web=1} for in-browser open).
     * Use a Documents folder path base, not a {@code :f:} folder share link.
     */
    static Optional<String> publishSharedCopy(Path htmlReport) {
        ConfigReader config = ConfigReader.getInstance();
        String folder = config.get("teams.report.share.folder", "").trim();
        String shareUrl = config.get("teams.report.share.url.base", "").trim();

        try {
            if (!folder.isBlank()) {
                Path destDir = Path.of(folder);
                Files.createDirectories(destDir);
                Path dest = destDir.resolve(htmlReport.getFileName().toString());
                Files.copy(htmlReport, dest, StandardCopyOption.REPLACE_EXISTING);
                LOG.info("HTML report copied for sharing: {}", dest.toAbsolutePath());
            }
        } catch (Exception ex) {
            LOG.error("Failed to copy HTML report to share folder '{}': {}", folder, ex.toString());
        }

        if (shareUrl.isBlank()) {
            return Optional.empty();
        }
        if (shareUrl.toLowerCase().contains("/:f:/")) {
            LOG.warn("teams.report.share.url.base is a folder share (:f:) — set a Documents "
                    + "folder path so the card can open the HTML file directly.");
        }
        return Optional.of(buildDirectFileUrl(shareUrl, htmlReport.getFileName().toString()));
    }

    static String buildDirectFileUrl(String urlBase, String fileName) {
        String base = urlBase.trim();
        // Allow "{file}" template, otherwise append file name to a folder path base.
        String encodedName = fileName.replace(" ", "%20");
        String url;
        if (base.contains("{file}")) {
            url = base.replace("{file}", encodedName);
        } else {
            if (base.contains("?")) {
                // Query-style share links cannot host a file name — use as-is.
                return base;
            }
            if (!base.endsWith("/")) {
                base = base + "/";
            }
            url = base + encodedName;
        }
        if (!url.contains("?")) {
            url = url + "?web=1";
        }
        return url;
    }

    static String buildSummaryCardPayload(String title, String suiteName, String status,
                                          int passed, int failed, int skipped,
                                          String environment, String browser,
                                          String reportFileName, String htmlLink) {
        String linkBlock;
        String actions;
        if (!htmlLink.isBlank()) {
            linkBlock = """
                    ,
                    {
                      "type": "TextBlock",
                      "text": "HTML report: **%s**",
                      "wrap": true,
                      "spacing": "Medium"
                    }
                    """.formatted(jsonEscape(reportFileName));
            actions = """
                    ,
                    "actions": [
                      {
                        "type": "Action.OpenUrl",
                        "title": "Open HTML report",
                        "url": "%s"
                      }
                    ]
                    """.formatted(jsonEscape(htmlLink));
        } else {
            linkBlock = """
                    ,
                    {
                      "type": "TextBlock",
                      "text": "Set teams.report.share.url.base for a clickable HTML report link.",
                      "wrap": true,
                      "isSubtle": true,
                      "spacing": "Medium",
                      "size": "Small"
                    }
                    """;
            actions = "";
        }

        return """
                {
                  "type": "message",
                  "attachments": [
                    {
                      "contentType": "application/vnd.microsoft.card.adaptive",
                      "contentUrl": null,
                      "content": {
                        "$schema": "http://adaptivecards.io/schemas/adaptive-card.json",
                        "type": "AdaptiveCard",
                        "version": "1.4",
                        "summary": "%s",
                        "body": [
                          {
                            "type": "TextBlock",
                            "size": "Large",
                            "weight": "Bolder",
                            "text": "%s",
                            "wrap": true,
                            "color": "%s"
                          },
                          {
                            "type": "FactSet",
                            "facts": [
                              { "title": "Suite", "value": "%s" },
                              { "title": "Status", "value": "%s" },
                              { "title": "Passed", "value": "%d" },
                              { "title": "Failed", "value": "%d" },
                              { "title": "Skipped", "value": "%d" },
                              { "title": "Environment", "value": "%s" },
                              { "title": "Browser", "value": "%s" }
                            ]
                          }%s
                        ]%s
                      }
                    }
                  ]
                }
                """.formatted(
                jsonEscape(suiteName + " " + status),
                jsonEscape(title),
                failed > 0 ? "Attention" : "Good",
                jsonEscape(suiteName),
                jsonEscape(status),
                passed,
                failed,
                skipped,
                jsonEscape(environment),
                jsonEscape(browser),
                linkBlock,
                actions
        );
    }

    private static String jsonEscape(String value) {
        if (value == null) {
            return "";
        }
        return value
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\r", "\\r")
                .replace("\n", "\\n")
                .replace("\t", "\\t");
    }

    private static String truncate(String body) {
        if (body == null) {
            return "";
        }
        String trimmed = body.trim();
        return trimmed.length() <= 300 ? trimmed : trimmed.substring(0, 300) + "...";
    }
}
