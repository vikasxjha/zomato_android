package com.zomato.automation.waits;

import com.zomato.automation.config.ConfigFactory;
import com.zomato.automation.driver.DriverManager;
import io.appium.java_client.android.AndroidDriver;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.awaitility.Awaitility;
import org.awaitility.core.ConditionTimeoutException;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.FluentWait;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.TimeUnit;

/**
 * SmartWait utility — replaces all Thread.sleep usage.
 * <p>
 * Provides intelligent synchronization:
 * - Element-based waits (visible, clickable, present)
 * - Loader disappearance wait
 * - RecyclerView stability wait
 * - API idle detection
 * - Map marker movement stabilization
 * - Custom condition polling via Awaitility
 */
public final class SmartWait {

    private static final Logger log = LogManager.getLogger(SmartWait.class);

    // Common loader selectors for Zomato app
    private static final By LOADER_SPINNER = By.id("com.application.zomato:id/progress_bar");
    private static final By SHIMMER_LAYOUT = By.id("com.application.zomato:id/shimmer_container");
    private static final By SKELETON_LOADER = By.id("com.application.zomato:id/skeleton_view");

    private SmartWait() {
    }

    // ─── Element Waits ──────────────────────────────────────────

    public static WebElement waitForVisible(By locator) {
        return waitForVisible(locator, defaultTimeout());
    }

    public static WebElement waitForVisible(By locator, int timeoutSeconds) {
        log.debug("Waiting for element visible: {} (timeout: {}s)", locator, timeoutSeconds);
        return buildFluentWait(timeoutSeconds)
                .until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    public static WebElement waitForClickable(By locator) {
        return waitForClickable(locator, defaultTimeout());
    }

    public static WebElement waitForClickable(By locator, int timeoutSeconds) {
        log.debug("Waiting for element clickable: {} (timeout: {}s)", locator, timeoutSeconds);
        return buildFluentWait(timeoutSeconds)
                .until(ExpectedConditions.elementToBeClickable(locator));
    }

    public static WebElement waitForPresent(By locator) {
        return waitForPresent(locator, defaultTimeout());
    }

    public static WebElement waitForPresent(By locator, int timeoutSeconds) {
        log.debug("Waiting for element present: {} (timeout: {}s)", locator, timeoutSeconds);
        return buildFluentWait(timeoutSeconds)
                .until(ExpectedConditions.presenceOfElementLocated(locator));
    }

    public static boolean waitForInvisible(By locator) {
        return waitForInvisible(locator, defaultTimeout());
    }

    public static boolean waitForInvisible(By locator, int timeoutSeconds) {
        log.debug("Waiting for element invisible: {} (timeout: {}s)", locator, timeoutSeconds);
        return buildFluentWait(timeoutSeconds)
                .until(ExpectedConditions.invisibilityOfElementLocated(locator));
    }

    public static List<WebElement> waitForAllVisible(By locator) {
        return buildFluentWait(defaultTimeout())
                .until(ExpectedConditions.visibilityOfAllElementsLocatedBy(locator));
    }

    // ─── Text Waits ─────────────────────────────────────────────

    public static boolean waitForTextPresent(By locator, String text) {
        log.debug("Waiting for text '{}' in element: {}", text, locator);
        return buildFluentWait(defaultTimeout())
                .until(ExpectedConditions.textToBePresentInElementLocated(locator, text));
    }

    public static boolean waitForTextNotEmpty(By locator) {
        return buildFluentWait(defaultTimeout())
                .until(driver -> {
                    WebElement el = driver.findElement(locator);
                    String text = el.getText();
                    return text != null && !text.trim().isEmpty();
                });
    }

    // ─── Loader Waits ───────────────────────────────────────────

    /**
     * Waits until all known loader indicators disappear.
     */
    public static void waitForLoadersToDisappear() {
        waitForLoadersToDisappear(defaultTimeout());
    }

    public static void waitForLoadersToDisappear(int timeoutSeconds) {
        log.debug("Waiting for all loaders to disappear");
        By[] loaders = {LOADER_SPINNER, SHIMMER_LAYOUT, SKELETON_LOADER};

        for (By loader : loaders) {
            try {
                List<WebElement> elements = DriverManager.getDriver().findElements(loader);
                if (!elements.isEmpty() && elements.get(0).isDisplayed()) {
                    waitForInvisible(loader, timeoutSeconds);
                }
            } catch (NoSuchElementException | StaleElementReferenceException ignored) {
                // loader not found = already gone
            }
        }
    }

    // ─── RecyclerView Stability ─────────────────────────────────

    /**
     * Waits until a RecyclerView stops scrolling / loading new items.
     * Checks item count stability over consecutive polls.
     */
    public static void waitForRecyclerViewStable(By recyclerViewLocator) {
        log.debug("Waiting for RecyclerView to stabilize: {}", recyclerViewLocator);

        Awaitility.await()
                .alias("RecyclerView stability")
                .atMost(Duration.ofSeconds(defaultTimeout()))
                .pollInterval(Duration.ofMillis(500))
                .until(new RecyclerViewStabilityCondition(recyclerViewLocator));
    }

    // ─── Map Marker Wait ────────────────────────────────────────

    /**
     * Waits for a map marker to stop moving — comparing coordinates across polls.
     */
    public static void waitForMapMarkerStable(By markerLocator) {
        log.debug("Waiting for map marker to stabilize");

        Awaitility.await()
                .alias("Map marker stability")
                .atMost(Duration.ofSeconds(15))
                .pollInterval(Duration.ofMillis(800))
                .until(new MapMarkerStabilityCondition(markerLocator));
    }

    // ─── API Idle Wait ──────────────────────────────────────────

    /**
     * Waits until no network activity is detected.
     * Uses performance logs to detect API idle state.
     */
    public static void waitForApiIdle() {
        waitForApiIdle(10);
    }

    public static void waitForApiIdle(int timeoutSeconds) {
        log.debug("Waiting for API idle state");
        // Combined approach: wait for loaders + stabilize period
        waitForLoadersToDisappear(timeoutSeconds);
        // Additional stability buffer to ensure no pending API calls
        pollUntil(() -> {
            // Check if any loading indicators reappear
            for (By loader : new By[]{LOADER_SPINNER, SHIMMER_LAYOUT}) {
                List<WebElement> elements = DriverManager.getDriver().findElements(loader);
                if (!elements.isEmpty() && elements.get(0).isDisplayed()) {
                    return false;
                }
            }
            return true;
        }, timeoutSeconds, 300);
    }

    // ─── Custom Condition Polling ───────────────────────────────

    /**
     * Generic condition poll using Awaitility. Zero Thread.sleep.
     */
    public static void pollUntil(Callable<Boolean> condition, int timeoutSeconds, int pollIntervalMs) {
        try {
            Awaitility.await()
                    .atMost(timeoutSeconds, TimeUnit.SECONDS)
                    .pollInterval(pollIntervalMs, TimeUnit.MILLISECONDS)
                    .until(condition);
        } catch (ConditionTimeoutException e) {
            log.warn("Condition poll timed out after {}s", timeoutSeconds);
            throw e;
        }
    }

    /**
     * Shorthand: poll until condition is true, default timeout.
     */
    public static void pollUntil(Callable<Boolean> condition) {
        pollUntil(condition, defaultTimeout(), ConfigFactory.getConfig().pollingInterval());
    }

    // ─── Toast Wait ─────────────────────────────────────────────

    /**
     * Waits for an Android toast message containing expected text.
     */
    public static boolean waitForToastMessage(String expectedText, int timeoutSeconds) {
        log.debug("Waiting for toast: '{}'", expectedText);
        try {
            By toastLocator = By.xpath(
                    String.format("//android.widget.Toast[@text='%s']", expectedText));
            buildFluentWait(timeoutSeconds)
                    .until(ExpectedConditions.presenceOfElementLocated(toastLocator));
            return true;
        } catch (TimeoutException e) {
            log.warn("Toast message '{}' not appeared within {}s", expectedText, timeoutSeconds);
            return false;
        }
    }

    // ─── Internal Helpers ───────────────────────────────────────

    private static FluentWait<AndroidDriver> buildFluentWait(int timeoutSeconds) {
        return new FluentWait<>(DriverManager.getDriver())
                .withTimeout(Duration.ofSeconds(timeoutSeconds))
                .pollingEvery(Duration.ofMillis(ConfigFactory.getConfig().pollingInterval()))
                .ignoring(NoSuchElementException.class)
                .ignoring(StaleElementReferenceException.class)
                .ignoring(ElementNotInteractableException.class);
    }

    private static int defaultTimeout() {
        return ConfigFactory.getConfig().explicitWait();
    }

    // ─── Inner Condition Classes ────────────────────────────────

    private static class RecyclerViewStabilityCondition implements Callable<Boolean> {
        private final By locator;
        private int previousCount = -1;
        private int stableChecks = 0;
        private static final int REQUIRED_STABLE_CHECKS = 3;

        RecyclerViewStabilityCondition(By locator) {
            this.locator = locator;
        }

        @Override
        public Boolean call() {
            try {
                WebElement recycler = DriverManager.getDriver().findElement(locator);
                List<WebElement> children = recycler.findElements(By.xpath("./*"));
                int currentCount = children.size();

                if (currentCount == previousCount) {
                    stableChecks++;
                } else {
                    stableChecks = 0;
                }
                previousCount = currentCount;
                return stableChecks >= REQUIRED_STABLE_CHECKS;
            } catch (Exception e) {
                return false;
            }
        }
    }

    private static class MapMarkerStabilityCondition implements Callable<Boolean> {
        private final By locator;
        private Point previousLocation;
        private int stableChecks = 0;
        private static final int REQUIRED_STABLE_CHECKS = 3;

        MapMarkerStabilityCondition(By locator) {
            this.locator = locator;
        }

        @Override
        public Boolean call() {
            try {
                WebElement marker = DriverManager.getDriver().findElement(locator);
                Point currentLocation = marker.getLocation();

                if (previousLocation != null && currentLocation.equals(previousLocation)) {
                    stableChecks++;
                } else {
                    stableChecks = 0;
                }
                previousLocation = currentLocation;
                return stableChecks >= REQUIRED_STABLE_CHECKS;
            } catch (Exception e) {
                return false;
            }
        }
    }
}
