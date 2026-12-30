package com.coldassurance.reporting;

import com.coldassurance.config.EnvironmentConfig;
import io.qameta.allure.Allure;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Attaches environment metadata to Allure reports.
 * Expanded in Stage 7 with screenshots and API attachments.
 */
public final class ReportContext {

    private ReportContext() {
    }

    public static void attachEnvironmentInfo() {
        EnvironmentConfig env = EnvironmentConfig.get();
        Map<String, String> info = new LinkedHashMap<>();
        info.put("Environment", env.environment());
        info.put("Base URL", env.baseUrl());
        info.put("Browser", env.browser());
        info.put("Headless", String.valueOf(env.headless()));
        info.put("Explicit Wait (s)", String.valueOf(env.explicitWaitSeconds()));

        StringBuilder body = new StringBuilder();
        info.forEach((k, v) -> body.append(k).append("=").append(v).append(System.lineSeparator()));
        Allure.addAttachment("Environment", "text/plain", body.toString(), ".txt");
    }
}
