package com.zomato.automation.reporting;

import com.zomato.automation.utils.ScreenshotUtil;
import io.qameta.allure.Allure;
import io.qameta.allure.Attachment;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;

/**
 * Allure reporting attachment utilities.
 * Attaches screenshots, page source, API responses, and network logs.
 */
public final class AllureReportManager {

    private static final Logger log = LogManager.getLogger(AllureReportManager.class);

    private AllureReportManager() {
    }

    @Attachment(value = "Screenshot: {name}", type = "image/png")
    public static byte[] attachScreenshot(String name) {
        log.debug("Attaching screenshot: {}", name);
        return ScreenshotUtil.captureScreenshot();
    }

    @Attachment(value = "Page Source", type = "text/xml")
    public static String attachPageSource() {
        log.debug("Attaching page source");
        return ScreenshotUtil.capturePageSource();
    }

    @Attachment(value = "API Response: {name}", type = "application/json")
    public static String attachApiResponse(String name, String responseBody) {
        log.debug("Attaching API response: {}", name);
        return responseBody;
    }

    @Attachment(value = "Network Log", type = "text/plain")
    public static String attachNetworkLog(String logContent) {
        return logContent;
    }

    @Attachment(value = "Test Data", type = "application/json")
    public static String attachTestData(String testDataJson) {
        return testDataJson;
    }

    /**
     * Attaches failure evidence: screenshot + page source.
     */
    public static void attachFailureEvidence(String testName) {
        try {
            attachScreenshot("FAILURE - " + testName);
            attachPageSource();
        } catch (Exception e) {
            log.warn("Failed to attach failure evidence: {}", e.getMessage());
        }
    }

    /**
     * Adds an Allure step with a given name.
     */
    public static void step(String stepName) {
        Allure.step(stepName);
    }

    /**
     * Adds a parameterized step in the report.
     */
    public static void step(String stepName, String... params) {
        String formattedStep = String.format(stepName, (Object[]) params);
        Allure.step(formattedStep);
    }

    /**
     * Attaches raw text content.
     */
    public static void attachText(String name, String content) {
        Allure.addAttachment(name, "text/plain", content);
    }

    /**
     * Attaches JSON content.
     */
    public static void attachJson(String name, String json) {
        Allure.addAttachment(name, "application/json", json);
    }
}
