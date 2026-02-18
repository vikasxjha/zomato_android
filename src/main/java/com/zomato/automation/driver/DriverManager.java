package com.zomato.automation.driver;

import com.zomato.automation.capabilities.CapabilityFactory;
import com.zomato.automation.config.ConfigFactory;
import com.zomato.automation.config.FrameworkConfig;
import io.appium.java_client.android.AndroidDriver;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.remote.DesiredCapabilities;

import java.net.MalformedURLException;
import java.net.URL;
import java.time.Duration;
import java.util.Objects;

/**
 * Thread-safe AppiumDriver factory with session recovery.
 * <p>
 * - ThreadLocal isolation for parallel execution
 * - Automatic session retry on crash
 * - Supports local emulator + BrowserStack
 */
public final class DriverManager {

    private static final Logger log = LogManager.getLogger(DriverManager.class);
    private static final ThreadLocal<AndroidDriver> DRIVER_POOL = new ThreadLocal<>();
    private static final ThreadLocal<Integer> SESSION_RETRY_COUNT = ThreadLocal.withInitial(() -> 0);
    private static final int MAX_SESSION_RETRIES = 3;

    private DriverManager() {
    }

    /**
     * Returns the driver for the current thread. Creates one if absent.
     */
    public static AndroidDriver getDriver() {
        if (DRIVER_POOL.get() == null) {
            initializeDriver();
        }
        return DRIVER_POOL.get();
    }

    /**
     * Initializes a new AndroidDriver based on execution config.
     */
    public static synchronized void initializeDriver() {
        FrameworkConfig config = ConfigFactory.getConfig();
        log.info("┌─── Initializing Driver Session ───────────────────────────");
        log.info("│ Environment : {}", config.environment());
        log.info("│ Execution   : {}", config.execution());
        log.info("│ Device      : {}", config.deviceName());
        log.info("└──────────────────────────────────────────────────────────");

        try {
            DesiredCapabilities capabilities = CapabilityFactory.buildCapabilities();
            URL serverUrl = resolveServerUrl(config);
            AndroidDriver driver = new AndroidDriver(serverUrl, capabilities);

            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(config.implicitWait()));

            DRIVER_POOL.set(driver);
            SESSION_RETRY_COUNT.set(0);
            log.info("Driver session created successfully. SessionId: {}", driver.getSessionId());
        } catch (Exception e) {
            log.error("Failed to create driver session: {}", e.getMessage());
            handleSessionCreationFailure(e);
        }
    }

    /**
     * Quits the driver and cleans up ThreadLocal state.
     */
    public static void quitDriver() {
        AndroidDriver driver = DRIVER_POOL.get();
        if (driver != null) {
            try {
                log.info("Quitting driver session: {}", driver.getSessionId());
                driver.quit();
            } catch (Exception e) {
                log.warn("Error quitting driver session: {}", e.getMessage());
            } finally {
                DRIVER_POOL.remove();
                SESSION_RETRY_COUNT.remove();
            }
        }
    }

    /**
     * Attempts to recover a crashed session by re-creating the driver.
     */
    public static boolean recoverSession() {
        int retryCount = SESSION_RETRY_COUNT.get();
        if (retryCount >= MAX_SESSION_RETRIES) {
            log.error("Max session recovery attempts ({}) reached. Giving up.", MAX_SESSION_RETRIES);
            return false;
        }

        log.warn("Attempting session recovery (attempt {}/{})", retryCount + 1, MAX_SESSION_RETRIES);
        SESSION_RETRY_COUNT.set(retryCount + 1);

        try {
            quitDriver();
        } catch (Exception ignored) {
            // best effort cleanup
        }

        try {
            initializeDriver();
            return true;
        } catch (Exception e) {
            log.error("Session recovery failed: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Returns true if the current session is alive and responsive.
     */
    public static boolean isSessionActive() {
        try {
            AndroidDriver driver = DRIVER_POOL.get();
            if (driver == null) return false;
            // Lightweight health check
            driver.getSessionId();
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Resolves the Appium server URL based on execution environment.
     */
    private static URL resolveServerUrl(FrameworkConfig config) {
        try {
            if (ConfigFactory.isBrowserStack()) {
                String bsUrl = String.format("https://%s:%s@%s/wd/hub",
                        config.browserStackUsername(),
                        config.browserStackAccessKey(),
                        config.browserStackServer());
                return new URL(bsUrl);
            }
            return new URL(config.appiumServerUrl());
        } catch (MalformedURLException e) {
            throw new IllegalStateException("Invalid Appium server URL", e);
        }
    }

    /**
     * Handles session creation failure with retry logic.
     */
    private static void handleSessionCreationFailure(Exception e) {
        FrameworkConfig config = ConfigFactory.getConfig();
        if (config.retrySessionRecovery()) {
            int retryCount = SESSION_RETRY_COUNT.get();
            if (retryCount < MAX_SESSION_RETRIES) {
                SESSION_RETRY_COUNT.set(retryCount + 1);
                log.warn("Retrying driver creation (attempt {}/{})", retryCount + 1, MAX_SESSION_RETRIES);
                try {
                    Thread.sleep(2000L * (retryCount + 1)); // progressive backoff
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                }
                initializeDriver();
                return;
            }
        }
        throw new RuntimeException("Unable to create driver session after retries", e);
    }
}
