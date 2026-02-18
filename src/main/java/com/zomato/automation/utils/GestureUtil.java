package com.zomato.automation.utils;

import com.zomato.automation.driver.DriverManager;
import io.appium.java_client.android.AndroidDriver;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.*;
import org.openqa.selenium.interactions.PointerInput;
import org.openqa.selenium.interactions.Sequence;

import java.time.Duration;
import java.util.Collections;

/**
 * Gesture utilities: scroll, swipe, tap, long press.
 */
public final class GestureUtil {

    private static final Logger log = LogManager.getLogger(GestureUtil.class);

    private GestureUtil() {
    }

    public static void scrollDown() {
        scroll(Direction.DOWN);
    }

    public static void scrollUp() {
        scroll(Direction.UP);
    }

    public static void swipeLeft() {
        scroll(Direction.LEFT);
    }

    public static void swipeRight() {
        scroll(Direction.RIGHT);
    }

    /**
     * Scrolls until an element is visible (max attempts).
     */
    public static WebElement scrollToElement(By locator, int maxScrolls) {
        for (int i = 0; i < maxScrolls; i++) {
            try {
                WebElement element = DriverManager.getDriver().findElement(locator);
                if (element.isDisplayed()) {
                    log.debug("Element found after {} scroll(s)", i);
                    return element;
                }
            } catch (NoSuchElementException ignored) {
            }
            scrollDown();
        }
        throw new NoSuchElementException("Element not found after " + maxScrolls + " scrolls: " + locator);
    }

    /**
     * UiAutomator scroll to text (fast for Android).
     */
    public static WebElement scrollToText(String text) {
        log.debug("Scrolling to text: {}", text);
        return DriverManager.getDriver().findElement(
                io.appium.java_client.AppiumBy.androidUIAutomator(
                        String.format("new UiScrollable(new UiSelector().scrollable(true))" +
                                ".scrollIntoView(new UiSelector().textContains(\"%s\"))", text)));
    }

    public static void tap(int x, int y) {
        log.debug("Tapping at ({}, {})", x, y);
        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        Sequence tap = new Sequence(finger, 0);
        tap.addAction(finger.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), x, y));
        tap.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
        tap.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
        DriverManager.getDriver().perform(Collections.singletonList(tap));
    }

    public static void longPress(WebElement element, Duration duration) {
        log.debug("Long pressing element for {}ms", duration.toMillis());
        Point center = getCenter(element);
        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        Sequence longPress = new Sequence(finger, 0);
        longPress.addAction(finger.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(),
                center.getX(), center.getY()));
        longPress.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
        longPress.addAction(finger.createPointerMove(duration, PointerInput.Origin.viewport(),
                center.getX(), center.getY()));
        longPress.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
        DriverManager.getDriver().perform(Collections.singletonList(longPress));
    }

    // ─── Internal ───────────────────────────────────────────────

    private static void scroll(Direction direction) {
        AndroidDriver driver = DriverManager.getDriver();
        Dimension size = driver.manage().window().getSize();
        int centerX = size.getWidth() / 2;
        int centerY = size.getHeight() / 2;

        int startX, startY, endX, endY;
        switch (direction) {
            case DOWN -> {
                startX = centerX; startY = (int) (size.getHeight() * 0.7);
                endX = centerX; endY = (int) (size.getHeight() * 0.3);
            }
            case UP -> {
                startX = centerX; startY = (int) (size.getHeight() * 0.3);
                endX = centerX; endY = (int) (size.getHeight() * 0.7);
            }
            case LEFT -> {
                startX = (int) (size.getWidth() * 0.8); startY = centerY;
                endX = (int) (size.getWidth() * 0.2); endY = centerY;
            }
            case RIGHT -> {
                startX = (int) (size.getWidth() * 0.2); startY = centerY;
                endX = (int) (size.getWidth() * 0.8); endY = centerY;
            }
            default -> throw new IllegalArgumentException("Unknown direction: " + direction);
        }

        performSwipe(startX, startY, endX, endY);
    }

    private static void performSwipe(int startX, int startY, int endX, int endY) {
        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        Sequence swipe = new Sequence(finger, 0);
        swipe.addAction(finger.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), startX, startY));
        swipe.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
        swipe.addAction(finger.createPointerMove(Duration.ofMillis(600), PointerInput.Origin.viewport(), endX, endY));
        swipe.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
        DriverManager.getDriver().perform(Collections.singletonList(swipe));
    }

    private static Point getCenter(WebElement element) {
        Rectangle rect = element.getRect();
        return new Point(rect.getX() + rect.getWidth() / 2, rect.getY() + rect.getHeight() / 2);
    }

    public enum Direction {
        UP, DOWN, LEFT, RIGHT
    }
}
