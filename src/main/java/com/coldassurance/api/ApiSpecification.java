package com.coldassurance.api;

import com.coldassurance.config.AuthSession;
import com.coldassurance.config.EnvironmentConfig;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.filter.log.LogDetail;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import io.restassured.specification.ResponseSpecification;

/**
 * Shared REST Assured request/response specifications.
 */
public final class ApiSpecification {

    private ApiSpecification() {
    }

    public static RequestSpecification baseRequest() {
        EnvironmentConfig config = EnvironmentConfig.get();
        String baseUri = resolveBaseUri(config);

        RequestSpecBuilder builder = new RequestSpecBuilder()
                .setBaseUri(baseUri)
                .setContentType(ContentType.JSON)
                .setAccept(ContentType.JSON)
                .addHeader("Origin", config.baseUrl().replaceAll("/$", ""))
                .log(LogDetail.URI);

        AuthSession auth = AuthSession.current();
        if (auth.isAuthenticatedSessionAvailable()) {
            builder.addHeader("Authorization", "Bearer " + auth.sessionToken());
        }

        return builder.build();
    }

    public static ResponseSpecification successResponse() {
        return new ResponseSpecBuilder()
                .expectStatusCode(200)
                .expectContentType(ContentType.JSON)
                .build();
    }

    public static String resolveBaseUri(EnvironmentConfig config) {
        String configured = config.apiBaseUri();
        if (configured != null && !configured.isBlank()) {
            return configured.replaceAll("/$", "");
        }
        // Same-origin API observed on QA (relative /auth and /api paths).
        return config.baseUrl().replaceAll("/$", "");
    }
}
