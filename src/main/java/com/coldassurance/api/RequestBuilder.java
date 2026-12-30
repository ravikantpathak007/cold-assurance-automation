package com.coldassurance.api;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.util.Map;

/**
 * Thin verb helpers over REST Assured using {@link ApiSpecification}.
 */
public final class RequestBuilder {

    private RequestBuilder() {
    }

    public static RequestSpecification givenSpec() {
        return RestAssured.given().spec(ApiSpecification.baseRequest());
    }

    public static Response get(String path) {
        return givenSpec().when().get(path).then().extract().response();
    }

    public static Response get(String path, Map<String, ?> queryParams) {
        return givenSpec().queryParams(queryParams).when().get(path).then().extract().response();
    }

    public static Response post(String path) {
        return givenSpec().when().post(path).then().extract().response();
    }

    public static Response post(String path, Object body) {
        return givenSpec().body(body).when().post(path).then().extract().response();
    }

    public static Response put(String path, Object body) {
        return givenSpec().body(body).when().put(path).then().extract().response();
    }

    public static Response patch(String path, Object body) {
        return givenSpec().body(body).when().patch(path).then().extract().response();
    }

    public static Response delete(String path) {
        return givenSpec().when().delete(path).then().extract().response();
    }
}
