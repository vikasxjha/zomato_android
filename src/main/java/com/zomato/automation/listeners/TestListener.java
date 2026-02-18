package com.zomato.automation.listeners;

import com.zomato.automation.config.ConfigFactory;
import com.zomato.automation.driver.DriverManager;
import com.zomato.automation.reporting.AllureReportManager;
import com.zomato.automation.reporting.StepLogger;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.*;

/**
 * TestNG listener for test lifecycle events.
 * Handles:
 * - Session initialization/teardown
 * - Screenshot on failure
 * - Page source on failure
 * - Allure attachments
 * - Structured logging
 */
public class TestListener implements ITestListener, ISuiteListener {

    private static final Logger log = LogManager.getLogger(TestListener.class);

    @Override
    public void onStart(ISuite suite) {
        log.info("═══════════════════════════════════════════════════════════");
        log.info(" SUITE START: {}", suite.getName());
        log.info(" Environment: {} | Execution: {}",
                ConfigFactory.getEnvironment(), ConfigFactory.getConfig().execution());
        log.info("═══════════════════════════════════════════════════════════");
    }

    @Override
    public void onFinish(ISuite suite) {
        log.info("═══════════════════════════════════════════════════════════");
        log.info(" SUITE FINISH: {}", suite.getName());
        log.info("═══════════════════════════════════════════════════════════");
    }

    @Override
    public void onTestStart(ITestResult result) {
        String testName = getTestName(result);
        StepLogger.testStart(testName);
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        String testName = getTestName(result);
        StepLogger.testPass(testName);

        if (ConfigFactory.getConfig().screenshotOnPass()) {
            AllureReportManager.attachScreenshot("PASS - " + testName);
        }
    }

    @Override
    public void onTestFailure(ITestResult result) {
        String testName = getTestName(result);
        StepLogger.testFail(testName, result.getThrowable());

        // Attach failure evidence to Allure
        if (ConfigFactory.getConfig().screenshotOnFailure()) {
            AllureReportManager.attachFailureEvidence(testName);
        }

        if (ConfigFactory.getConfig().pageSourceOnFailure()) {
            AllureReportManager.attachPageSource();
        }
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        String reason = result.getThrowable() != null
                ? result.getThrowable().getMessage()
                : "No reason provided";
        StepLogger.testSkip(getTestName(result), reason);
    }

    @Override
    public void onTestFailedButWithinSuccessPercentage(ITestResult result) {
        // no-op
    }

    @Override
    public void onStart(ITestContext context) {
        log.info("Test context started: {}", context.getName());
    }

    @Override
    public void onFinish(ITestContext context) {
        log.info("Test context finished: {} | Passed: {} | Failed: {} | Skipped: {}",
                context.getName(),
                context.getPassedTests().size(),
                context.getFailedTests().size(),
                context.getSkippedTests().size());
    }

    private String getTestName(ITestResult result) {
        return result.getTestClass().getRealClass().getSimpleName()
                + "." + result.getMethod().getMethodName();
    }
}
