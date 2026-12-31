package com.coldassurance.api;

import com.coldassurance.constants.FrameworkEnums.HttpHeader;
import com.coldassurance.reporting.ApiAttachment;
import io.restassured.module.jsv.JsonSchemaValidator;
import io.restassured.response.Response;
import org.testng.Assert;

/**
 * Common response assertions and evidence capture.
 */
public final class ResponseValidator {

    private ResponseValidator() {
    }

    public static void assertStatus(Response response, int expectedStatus) {
        ApiAttachment.attach(response);
        Assert.assertEquals(response.statusCode(), expectedStatus,
                "Unexpected status. Body: " + response.asString());
    }

    public static void assertJsonContentType(Response response) {
        String contentType = response.getContentType();
        Assert.assertTrue(contentType != null && contentType.contains("application/json"),
                "Expected JSON content type, got: " + contentType);
    }

    public static String requireRequestId(Response response) {
        String requestId = response.getHeader(HttpHeader.REQUEST_ID.value());
        Assert.assertNotNull(requestId, "Missing " + HttpHeader.REQUEST_ID.value() + " header");
        Assert.assertFalse(requestId.isBlank(), "Blank " + HttpHeader.REQUEST_ID.value());
        return requestId;
    }

    public static void assertResponseTimeUnder(Response response, long maxMillis) {
        Assert.assertTrue(response.time() <= maxMillis,
                "Response time " + response.time() + "ms exceeded " + maxMillis + "ms");
    }

    public static void assertJsonSchema(Response response, String classpathSchema) {
        response.then().assertThat().body(JsonSchemaValidator.matchesJsonSchemaInClasspath(classpathSchema));
    }
}
