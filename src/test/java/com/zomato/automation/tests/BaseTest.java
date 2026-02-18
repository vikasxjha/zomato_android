package com.zomato.automation.tests;

import com.zomato.automation.config.ConfigFactory;
import com.zomato.automation.data.TestDataFactory;
import com.zomato.automation.driver.DriverManager;
import com.zomato.automation.listeners.InfraRetryAnalyzer;
import com.zomato.automation.listeners.TestListener;
import com.zomato.automation.models.TestUser;
import com.zomato.automation.reporting.AllureReportManager;
import com.zomato.automation.utils.JsonUtil;
import io.qameta.allure.Allure;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.ITestResult;
import org.testng.annotations.*;

/**
 * Base test class — all test classes extend this.
 * Provides:
 * - Driver lifecycle management (before/after method)
 * - ThreadLocal test data per test
 * - Allure environment info
 * - Retry for infrastructure failures only
 */
@Listeners({TestListener.class})
public abstract class BaseTest {

    protected final Logger log = LogManager.getLogger(getClass());
    protected final ThreadLocal<TestUser> testUser = new ThreadLocal<>();

    @BeforeSuite(alwaysRun = true)
    public void suiteSetup() {
        log.info("Framework version: 1.0.0 | Java: {} | OS: {}",
                System.getProperty("java.version"),
                System.getProperty("os.name"));

        // Set Allure environment properties
        Allure.parameter("Environment", ConfigFactory.getEnvironment());
        Allure.parameter("Execution", ConfigFactory.getConfig().execution());
        Allure.parameter("Platform", ConfigFactory.getConfig().platform());
    }

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        log.info("──── Test Setup: Initializing driver ────");
        DriverManager.initializeDriver();

        // Generate unique test data per thread
        TestUser user = TestDataFactory.randomUser();
        testUser.set(user);
        AllureReportManager.attachTestData(JsonUtil.toPrettyJson(user));

        log.info("Test user: {} | City: {}", user.getName(), user.getCity());
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown(ITestResult result) {
        log.info("──── Test Teardown: Cleaning up ────");

        try {
            if (result.getStatus() == ITestResult.FAILURE) {
                captureFailureArtifacts(result);
            }
        } finally {
            DriverManager.quitDriver();
            testUser.remove();
        }
    }

    @AfterSuite(alwaysRun = true)
    public void suiteTeardown() {
        log.info("Suite teardown complete");
    }

    /**
     * Returns the test user for the current thread.
     */
    protected TestUser getUser() {
        return testUser.get();
    }

    /**
     * Captures failure artifacts for debugging.
     */
    private void captureFailureArtifacts(ITestResult result) {
        try {
            String testName = result.getMethod().getMethodName();
            AllureReportManager.attachScreenshot("FAILURE - " + testName);
            AllureReportManager.attachPageSource();
        } catch (Exception e) {
            log.warn("Failed to capture failure artifacts: {}", e.getMessage());
        }
    }

    /**
     * Returns the default retry analyzer for infrastructure failures.
     */
    protected Class<InfraRetryAnalyzer> getRetryAnalyzer() {
        return InfraRetryAnalyzer.class;
    }
}
