package com.zomato.automation.driver;

import io.appium.java_client.android.AndroidDriver;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.HashMap;
import java.util.Map;

/**
 * Provides convenience wrappers around driver actions:
 * app lifecycle, context switching, deep links.
 */
public final class DriverActions {

    private static final Logger log = LogManager.getLogger(DriverActions.class);

    private DriverActions() {
    }

    public static void resetApp() {
        log.info("Resetting app to initial state");
        AndroidDriver driver = DriverManager.getDriver();
        driver.terminateApp(driver.getCapabilities().getCapability("appPackage").toString());
        driver.activateApp(driver.getCapabilities().getCapability("appPackage").toString());
    }

    public static void backgroundApp(int seconds) {
        log.info("Backgrounding app for {} seconds", seconds);
        DriverManager.getDriver().runAppInBackground(java.time.Duration.ofSeconds(seconds));
    }

    public static void terminateApp() {
        AndroidDriver driver = DriverManager.getDriver();
        String pkg = driver.getCapabilities().getCapability("appPackage").toString();
        log.info("Terminating app: {}", pkg);
        driver.terminateApp(pkg);
    }

    public static void activateApp() {
        AndroidDriver driver = DriverManager.getDriver();
        String pkg = driver.getCapabilities().getCapability("appPackage").toString();
        log.info("Activating app: {}", pkg);
        driver.activateApp(pkg);
    }

    public static void toggleWifi() {
        log.info("Toggling WiFi connection");
        DriverManager.getDriver().toggleWifi();
    }

    public static void toggleAirplaneMode() {
        log.info("Toggling airplane mode");
        DriverManager.getDriver().toggleAirplaneMode();
    }

    public static void openDeepLink(String url) {
        log.info("Opening deep link: {}", url);
        Map<String, Object> params = new HashMap<>();
        params.put("url", url);
        params.put("package", DriverManager.getDriver()
                .getCapabilities().getCapability("appPackage").toString());
        DriverManager.getDriver().executeScript("mobile: deepLink", params);
    }

    public static void hideKeyboard() {
        try {
            DriverManager.getDriver().hideKeyboard();
        } catch (Exception e) {
            log.debug("Keyboard not visible, skip hiding");
        }
    }

    public static boolean isAppInstalled(String packageName) {
        return DriverManager.getDriver().isAppInstalled(packageName);
    }
}
