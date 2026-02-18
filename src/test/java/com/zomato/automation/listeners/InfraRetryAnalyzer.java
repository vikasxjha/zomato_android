package com.zomato.automation.listeners;

import com.zomato.automation.config.ConfigFactory;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.NoSuchSessionException;
import org.openqa.selenium.WebDriverException;
import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

/**
 * Retry analyzer that ONLY retries infrastructure failures.
 * <p>
 * Retries for:
 * - Driver session crashes (NoSuchSessionException)
 * - WebDriver connection failures
 * - Appium server unreachable
 * <p>
 * Does NOT retry for:
 * - AssertionError (test logic failures)
 * - Application bugs (expected failures)
 */
public class InfraRetryAnalyzer implements IRetryAnalyzer {

    private static final Logger log = LogManager.getLogger(InfraRetryAnalyzer.class);
    private int retryCount = 0;

    @Override
    public boolean retry(ITestResult result) {
        int maxRetry = ConfigFactory.getConfig().retryMaxCount();

        if (retryCount >= maxRetry) {
            return false;
        }

        Throwable cause = result.getThrowable();

        if (isInfrastructureFailure(cause)) {
            retryCount++;
            log.warn("Infrastructure failure detected — retrying ({}/{}): {}",
                    retryCount, maxRetry, cause.getClass().getSimpleName());
            return true;
        }

        log.debug("Assertion/application failure — NOT retrying: {}", cause.getMessage());
        return false;
    }

    /**
     * Classifies the failure as infrastructure vs. test logic.
     */
    private boolean isInfrastructureFailure(Throwable cause) {
        if (cause == null) return false;

        // Assertion failures = genuine test failures → do NOT retry
        if (cause instanceof AssertionError) {
            return false;
        }

        // WebDriver / Appium infrastructure failures → retry
        if (cause instanceof NoSuchSessionException) return true;
        if (cause instanceof WebDriverException) {
            String msg = cause.getMessage();
            if (msg != null) {
                return msg.contains("session")
                        || msg.contains("connection refused")
                        || msg.contains("Connection reset")
                        || msg.contains("unreachable")
                        || msg.contains("ECONNREFUSED")
                        || msg.contains("socket hang up");
            }
        }

        // Connection / timeout errors
        if (cause instanceof java.net.ConnectException) return true;
        if (cause instanceof java.net.SocketTimeoutException) return true;

        // Check nested cause
        if (cause.getCause() != null) {
            return isInfrastructureFailure(cause.getCause());
        }

        return false;
    }
}
