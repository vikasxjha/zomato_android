package com.zomato.automation.api;

import com.zomato.automation.config.ConfigFactory;
import com.zomato.automation.reporting.AllureReportManager;
import com.zomato.automation.reporting.StepLogger;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.LogDetail;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Map;

/**
 * RestAssured API client for backend validation.
 * Pre-configured with base URL, auth token, Allure integration, and logging.
 */
public final class ApiClient {

    private static final Logger log = LogManager.getLogger(ApiClient.class);

    private ApiClient() {
    }

    /**
     * Builds the base request spec with auth, content type, and Allure filter.
     */
    private static RequestSpecification baseSpec() {
        return new RequestSpecBuilder()
                .setBaseUri(ConfigFactory.getConfig().apiBaseUrl())
                .setContentType(ContentType.JSON)
                .addHeader("Authorization", "Bearer " + ConfigFactory.getConfig().apiAuthToken())
                .addHeader("X-Zomato-Client", "automation-framework")
                .addFilter(new AllureRestAssured())
                .log(LogDetail.ALL)
                .build();
    }

    public static Response get(String endpoint) {
        log.info("API GET: {}", endpoint);
        Response response = RestAssured.given()
                .spec(baseSpec())
                .get(endpoint);
        logResponse("GET", endpoint, response);
        return response;
    }

    public static Response get(String endpoint, Map<String, ?> queryParams) {
        log.info("API GET: {} with params: {}", endpoint, queryParams);
        Response response = RestAssured.given()
                .spec(baseSpec())
                .queryParams(queryParams)
                .get(endpoint);
        logResponse("GET", endpoint, response);
        return response;
    }

    public static Response post(String endpoint, Object body) {
        log.info("API POST: {}", endpoint);
        Response response = RestAssured.given()
                .spec(baseSpec())
                .body(body)
                .post(endpoint);
        logResponse("POST", endpoint, response);
        return response;
    }

    public static Response put(String endpoint, Object body) {
        log.info("API PUT: {}", endpoint);
        Response response = RestAssured.given()
                .spec(baseSpec())
                .body(body)
                .put(endpoint);
        logResponse("PUT", endpoint, response);
        return response;
    }

    public static Response delete(String endpoint) {
        log.info("API DELETE: {}", endpoint);
        Response response = RestAssured.given()
                .spec(baseSpec())
                .delete(endpoint);
        logResponse("DELETE", endpoint, response);
        return response;
    }

    public static Response patch(String endpoint, Object body) {
        log.info("API PATCH: {}", endpoint);
        Response response = RestAssured.given()
                .spec(baseSpec())
                .body(body)
                .patch(endpoint);
        logResponse("PATCH", endpoint, response);
        return response;
    }

    private static void logResponse(String method, String endpoint, Response response) {
        int statusCode = response.statusCode();
        StepLogger.apiCall(method, endpoint, statusCode);
        AllureReportManager.attachApiResponse(
                method + " " + endpoint + " [" + statusCode + "]",
                response.asPrettyString());
    }
}
