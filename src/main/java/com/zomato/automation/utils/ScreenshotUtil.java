package com.zomato.automation.utils;

import com.zomato.automation.driver.DriverManager;
import io.appium.java_client.android.AndroidDriver;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.*;

import java.util.Base64;

/**
 * Screenshot and page source capture utilities.
 */
public final class ScreenshotUtil {

    private static final Logger log = LogManager.getLogger(ScreenshotUtil.class);

    private ScreenshotUtil() {
    }

    /**
     * Takes a screenshot as byte array for Allure attachment.
     */
    public static byte[] captureScreenshot() {
        try {
            AndroidDriver driver = DriverManager.getDriver();
            return ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
        } catch (Exception e) {
            log.error("Failed to capture screenshot: {}", e.getMessage());
            return new byte[0];
        }
    }

    /**
     * Takes a screenshot as Base64 string.
     */
    public static String captureScreenshotBase64() {
        try {
            AndroidDriver driver = DriverManager.getDriver();
            return ((TakesScreenshot) driver).getScreenshotAs(OutputType.BASE64);
        } catch (Exception e) {
            log.error("Failed to capture Base64 screenshot: {}", e.getMessage());
            return "";
        }
    }

    /**
     * Captures the page source XML.
     */
    public static String capturePageSource() {
        try {
            return DriverManager.getDriver().getPageSource();
        } catch (Exception e) {
            log.error("Failed to capture page source: {}", e.getMessage());
            return "<error>Failed to capture page source</error>";
        }
    }
}
