package com.coldassurance.reporting;

import com.coldassurance.config.ConfigReader;
import com.coldassurance.config.EnvironmentConfig;
import com.coldassurance.utils.LoggerUtil;
import org.apache.logging.log4j.Logger;

import javax.mail.Authenticator;
import javax.mail.Message;
import javax.mail.Multipart;
import javax.mail.PasswordAuthentication;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeBodyPart;
import javax.mail.internet.MimeMessage;
import javax.mail.internet.MimeMultipart;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Properties;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Emails the generated HTML suite report when {@code email.report.enabled=true}.
 * Recipients are selected via {@code email.to}, {@code email.cc}/{@code email.bcc},
 * and/or named groups ({@code email.to.groups} → {@code email.group.*}).
 */
public final class EmailReportPublisher {

    private static final Logger LOG = LoggerUtil.getLogger(EmailReportPublisher.class);

    private EmailReportPublisher() {
    }

    public static void publishIfEnabled(String suiteName, Path htmlReport, int passed, int failed, int skipped) {
        ConfigReader config = ConfigReader.getInstance();
        boolean enabled = config.getBoolean("email.report.enabled", false);
        if (!enabled) {
            LOG.info("Email report disabled (email.report.enabled=false). HTML report remains at {}", htmlReport);
            return;
        }

        String host = config.get("email.smtp.host", "");
        String from = config.get("email.from", "");
        String to = resolveRecipients(config, "email.to", "email.to.groups");
        String cc = resolveRecipients(config, "email.cc", "email.cc.groups");
        String bcc = resolveRecipients(config, "email.bcc", "email.bcc.groups");

        if (host.isBlank() || from.isBlank() || to.isBlank()) {
            LOG.warn("Email enabled but smtp host / from / selected recipients incomplete — skipping send. "
                    + "Set email.to and/or email.to.groups (e.g. -Demail.to=you@company.com)");
            return;
        }

        int port = config.getInt("email.smtp.port", 587);
        boolean startTls = config.getBoolean("email.smtp.starttls", true);
        String username = config.get("email.smtp.username", "");
        String password = config.getOptional("email.smtp.password").orElse("");

        Properties props = new Properties();
        props.put("mail.smtp.host", host);
        props.put("mail.smtp.port", String.valueOf(port));
        props.put("mail.smtp.auth", String.valueOf(!username.isBlank()));
        props.put("mail.smtp.starttls.enable", String.valueOf(startTls));

        Session session = Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(username, password);
            }
        });

        try {
            String prefix = config.get("email.subject.prefix", "[Cold Assurance QA]");
            int total = passed + failed + skipped;
            if (total == 0) {
                LOG.warn("Skipping email publish for '{}' — suite recorded 0 results.", suiteName);
                return;
            }
            String status = failed > 0 ? "FAILED" : (passed > 0 ? "PASSED" : "COMPLETED");
            EnvironmentConfig env = EnvironmentConfig.get();
            String subject = String.format("%s %s — %s | P:%d F:%d S:%d | env=%s",
                    prefix, suiteName, status, passed, failed, skipped, env.environment());

            MimeMessage message = new MimeMessage(session);
            message.setFrom(new InternetAddress(from));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(to, false));
            if (!cc.isBlank()) {
                message.setRecipients(Message.RecipientType.CC, InternetAddress.parse(cc, false));
            }
            if (!bcc.isBlank()) {
                message.setRecipients(Message.RecipientType.BCC, InternetAddress.parse(bcc, false));
            }
            message.setSubject(subject);

            MimeBodyPart htmlPart = new MimeBodyPart();
            htmlPart.setContent(Files.readString(htmlReport), "text/html; charset=utf-8");

            MimeBodyPart attachment = new MimeBodyPart();
            attachment.attachFile(htmlReport.toFile());
            attachment.setFileName(htmlReport.getFileName().toString());

            Multipart multipart = new MimeMultipart();
            multipart.addBodyPart(htmlPart);
            multipart.addBodyPart(attachment);
            message.setContent(multipart);

            Transport.send(message);
            LOG.info("Suite HTML report emailed | to={} cc={} bcc={}", to, blankAsNone(cc), blankAsNone(bcc));
        } catch (Throwable ex) {
            LOG.error("Failed to email suite report: {}", ex.toString(), ex);
        }
    }

    static String resolveRecipients(ConfigReader config, String addressKey, String groupsKey) {
        Set<String> recipients = new LinkedHashSet<>();
        addAddresses(recipients, config.get(addressKey, ""));

        String groups = config.get(groupsKey, "");
        if (!groups.isBlank()) {
            for (String group : splitList(groups)) {
                String groupKey = "email.group." + group.toLowerCase(Locale.ROOT);
                String members = config.get(groupKey, "");
                if (members.isBlank()) {
                    LOG.warn("Unknown email recipient group '{}' (missing {})", group, groupKey);
                    continue;
                }
                addAddresses(recipients, members);
            }
        }

        return String.join(",", recipients);
    }

    private static void addAddresses(Set<String> target, String raw) {
        for (String address : splitList(raw)) {
            target.add(address);
        }
    }

    private static Iterable<String> splitList(String raw) {
        if (raw == null || raw.isBlank()) {
            return Set.of();
        }
        return Arrays.stream(raw.split("[,;]"))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    private static String blankAsNone(String value) {
        return value == null || value.isBlank() ? "(none)" : value;
    }
}
