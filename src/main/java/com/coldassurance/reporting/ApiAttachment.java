package com.coldassurance.reporting;

import com.coldassurance.constants.FrameworkEnums.HttpHeader;
import io.qameta.allure.Allure;
import io.restassured.response.Response;

/**
 * Attaches API evidence to Allure on validation.
 */
public final class ApiAttachment {

    private ApiAttachment() {
    }

    public static void attach(Response response) {
        String requestId = response.getHeader(HttpHeader.REQUEST_ID.value());
        StringBuilder summary = new StringBuilder();
        summary.append("status=").append(response.statusCode()).append(System.lineSeparator());
        summary.append("timeMs=").append(response.time()).append(System.lineSeparator());
        if (requestId != null) {
            summary.append("x-request-id=").append(requestId).append(System.lineSeparator());
        }
        Allure.addAttachment("API response meta", "text/plain", summary.toString(), ".txt");
        Allure.addAttachment("API response body", "application/json", response.asPrettyString(), ".json");
    }
}
