package com.zomato.automation.listeners;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

/**
 * Retry analyzer that retries ONLY on infrastructure failures.
 * Does NOT retry assertion failures.
 * <p>
 * Infrastructure failures include:
 * - SessionNotCreatedException
 * - WebDriverException (session crash)
 * - TimeoutException (Appium server timeout)
 * - Connection refused errors
 */
public class InfraRetryAnalyzer implements IRetryAnalyzer {

    private static final Logger log = LogManager.getLogger(InfraRetryAnalyzer.class);
    private static final int MAX_RETRY_COUNT = 2;
    private final ThreadLocal<Integer> retryCount = ThreadLocal.withInitial(() -> 0);

    @Override
    public boolean retry(ITestResult result) {
        Throwable throwable = result.getThrowable();

        if (throwable == null) {
            return false;
        }

        // NEVER retry assertion failures
        if (isAssertionFailure(throwable)) {
            log.debug("Assertion failure detected — will NOT retry: {}",
                    result.getMethod().getMethodName());
            return false;
        }

        // Retry only infrastructure/session failures
        if (isInfrastructureFailure(throwable)) {
            int currentRetry = retryCount.get();
            if (currentRetry < MAX_RETRY_COUNT) {
                retryCount.set(currentRetry + 1);
                log.warn("Infrastructure failure detected. Retrying test '{}' (attempt {}/{})",
                        result.getMethod().getMethodName(), currentRetry + 1, MAX_RETRY_COUNT);
                return true;
            }
            log.error("Max retries ({}) reached for infrastructure failure in '{}'",
                    MAX_RETRY_COUNT, result.getMethod().getMethodName());
        }

        return false;
    }

    private boolean isAssertionFailure(Throwable throwable) {
        return throwable instanceof AssertionError
                || throwable.getClass().getName().contains("AssertionError")
                || throwable.getClass().getName().contains("AssertionFailedError");
    }

    private boolean isInfrastructureFailure(Throwable throwable) {
        String message = getFullExceptionChain(throwable);
        return message.contains("SessionNotCreatedException")
                || message.contains("WebDriverException")
                || message.contains("UnreachableBrowserException")
                || message.contains("Connection refused")
                || message.contains("Session not found")
                || message.contains("session deleted")
                || message.contains("ECONNREFUSED")
                || message.contains("NoSuchSessionException")
                || message.contains("Unable to create a new remote session");
    }

    private String getFullExceptionChain(Throwable throwable) {
        StringBuilder sb = new StringBuilder();
        Throwable current = throwable;
        while (current != null) {
            sb.append(current.getClass().getName()).append(": ")
                    .append(current.getMessage()).append(" → ");
            current = current.getCause();
        }
        return sb.toString();
    }
}
