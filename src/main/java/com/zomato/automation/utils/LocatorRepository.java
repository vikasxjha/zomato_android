package com.zomato.automation.utils;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;

import java.io.IOException;
import java.io.InputStream;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Dynamic locator repository.
 * Loads locators from JSON files and resolves By strategies
 * with priority: accessibilityId → id → uiAutomator.
 * <p>
 * NEVER uses absolute XPath.
 */
public final class LocatorRepository {

    private static final Logger log = LogManager.getLogger(LocatorRepository.class);
    private static final ObjectMapper mapper = new ObjectMapper();
    private static final Map<String, JsonNode> locatorCache = new ConcurrentHashMap<>();
    private static final String LOCATOR_BASE_PATH = "locators/";

    private LocatorRepository() {
    }

    /**
     * Loads a locator file and caches it.
     *
     * @param screenName e.g., "home_screen" → loads locators/home_screen.json
     */
    public static void loadScreen(String screenName) {
        if (locatorCache.containsKey(screenName)) return;

        String path = LOCATOR_BASE_PATH + screenName + ".json";
        try (InputStream is = Thread.currentThread().getContextClassLoader().getResourceAsStream(path)) {
            if (is == null) {
                throw new IllegalArgumentException("Locator file not found: " + path);
            }
            JsonNode root = mapper.readTree(is);
            locatorCache.put(screenName, root);
            log.info("Loaded locator file: {}", path);
        } catch (IOException e) {
            throw new RuntimeException("Failed to parse locator file: " + path, e);
        }
    }

    /**
     * Resolves a By locator using priority strategy:
     * accessibilityId → id → uiAutomator → relative xpath (never absolute)
     *
     * @param screenName  screen file name (without .json)
     * @param elementName element key in JSON
     * @return By locator
     */
    public static By resolve(String screenName, String elementName) {
        loadScreen(screenName);
        JsonNode screenNode = locatorCache.get(screenName);
        JsonNode elementNode = screenNode.get(elementName);

        if (elementNode == null) {
            throw new IllegalArgumentException(
                    String.format("Element '%s' not found in screen '%s'", elementName, screenName));
        }

        // Priority 1: accessibilityId
        if (elementNode.has("accessibilityId")) {
            String value = elementNode.get("accessibilityId").asText();
            log.trace("Resolved {} via accessibilityId: {}", elementName, value);
            return AppiumBy.accessibilityId(value);
        }

        // Priority 2: id
        if (elementNode.has("id")) {
            String value = elementNode.get("id").asText();
            log.trace("Resolved {} via id: {}", elementName, value);
            return By.id(value);
        }

        // Priority 3: uiAutomator
        if (elementNode.has("uiAutomator")) {
            String value = elementNode.get("uiAutomator").asText();
            log.trace("Resolved {} via uiAutomator: {}", elementName, value);
            return AppiumBy.androidUIAutomator(value);
        }

        // Priority 4: relative xpath (never absolute)
        if (elementNode.has("xpath")) {
            String value = elementNode.get("xpath").asText();
            if (value.startsWith("/html") || value.startsWith("/hierarchy")) {
                throw new IllegalArgumentException(
                        "Absolute XPath is NOT allowed. Use relative XPath for: " + elementName);
            }
            log.trace("Resolved {} via xpath: {}", elementName, value);
            return By.xpath(value);
        }

        throw new IllegalArgumentException(
                String.format("No valid locator strategy found for '%s' in screen '%s'", elementName, screenName));
    }

    /**
     * Clears the locator cache (useful for hot-reload in dev).
     */
    public static void clearCache() {
        locatorCache.clear();
        log.info("Locator cache cleared");
    }

    /**
     * Custom AppiumBy wrapper to avoid direct Appium dependency in locator resolution.
     */
    static final class AppiumBy {
        static By accessibilityId(String id) {
            return io.appium.java_client.AppiumBy.accessibilityId(id);
        }

        static By androidUIAutomator(String expression) {
            return io.appium.java_client.AppiumBy.androidUIAutomator(expression);
        }
    }
}
