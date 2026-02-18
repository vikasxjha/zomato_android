package com.zomato.automation.pages;

import com.zomato.automation.driver.DriverManager;
import com.zomato.automation.reporting.StepLogger;
import com.zomato.automation.utils.GestureUtil;
import com.zomato.automation.utils.LocatorRepository;
import com.zomato.automation.waits.SmartWait;
import io.appium.java_client.android.AndroidDriver;
import io.qameta.allure.Step;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

import java.util.List;

/**
 * Abstract base page for all page objects and components.
 * Provides:
 * - Smart element interactions (with built-in waits)
 * - Locator resolution via repository
 * - Gesture support
 * - No Thread.sleep anywhere
 */
public abstract class BasePage {

    protected final Logger log = LogManager.getLogger(getClass());
    protected final String screenName;

    protected BasePage(String screenName) {
        this.screenName = screenName;
        LocatorRepository.loadScreen(screenName);
        log.debug("Initialized page: {} with locator screen: {}", getClass().getSimpleName(), screenName);
    }

    // ─── Driver Access ──────────────────────────────────────────

    protected AndroidDriver driver() {
        return DriverManager.getDriver();
    }

    // ─── Locator Resolution ─────────────────────────────────────

    /**
     * Resolves a locator from the JSON repository by element name.
     */
    protected By locator(String elementName) {
        return LocatorRepository.resolve(screenName, elementName);
    }

    // ─── Smart Element Interactions ─────────────────────────────

    @Step("Click on: {elementName}")
    protected void click(String elementName) {
        StepLogger.driverAction("click", elementName);
        WebElement element = SmartWait.waitForClickable(locator(elementName));
        element.click();
    }

    @Step("Click element")
    protected void click(By by) {
        WebElement element = SmartWait.waitForClickable(by);
        element.click();
    }

    @Step("Type '{text}' into: {elementName}")
    protected void type(String elementName, String text) {
        StepLogger.driverAction("type", elementName + " → " + text);
        WebElement element = SmartWait.waitForVisible(locator(elementName));
        element.clear();
        element.sendKeys(text);
    }

    @Step("Clear and type '{text}' into: {elementName}")
    protected void clearAndType(String elementName, String text) {
        WebElement element = SmartWait.waitForClickable(locator(elementName));
        element.click();
        element.clear();
        element.sendKeys(text);
    }

    @Step("Get text from: {elementName}")
    protected String getText(String elementName) {
        WebElement element = SmartWait.waitForVisible(locator(elementName));
        String text = element.getText();
        StepLogger.driverAction("getText", elementName + " = " + text);
        return text;
    }

    protected String getAttribute(String elementName, String attribute) {
        WebElement element = SmartWait.waitForPresent(locator(elementName));
        return element.getAttribute(attribute);
    }

    // ─── Element State Checks ───────────────────────────────────

    protected boolean isDisplayed(String elementName) {
        try {
            return SmartWait.waitForVisible(locator(elementName), 5).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    protected boolean isEnabled(String elementName) {
        try {
            return SmartWait.waitForPresent(locator(elementName), 5).isEnabled();
        } catch (Exception e) {
            return false;
        }
    }

    protected boolean isElementPresent(String elementName) {
        try {
            driver().findElement(locator(elementName));
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    // ─── Multiple Elements ──────────────────────────────────────

    protected List<WebElement> findAll(String elementName) {
        SmartWait.waitForPresent(locator(elementName));
        return driver().findElements(locator(elementName));
    }

    protected int getCount(String elementName) {
        return findAll(elementName).size();
    }

    // ─── Gestures ───────────────────────────────────────────────

    protected void scrollDown() {
        GestureUtil.scrollDown();
    }

    protected void scrollUp() {
        GestureUtil.scrollUp();
    }

    protected WebElement scrollToElement(String elementName) {
        return GestureUtil.scrollToElement(locator(elementName), 10);
    }

    protected WebElement scrollToText(String text) {
        return GestureUtil.scrollToText(text);
    }

    // ─── Waits ──────────────────────────────────────────────────

    protected void waitForLoaders() {
        SmartWait.waitForLoadersToDisappear();
    }

    protected void waitForApiIdle() {
        SmartWait.waitForApiIdle();
    }

    // ─── Page Validation ────────────────────────────────────────

    /**
     * Subclasses must implement this to validate the page is loaded.
     */
    public abstract boolean isLoaded();
}
