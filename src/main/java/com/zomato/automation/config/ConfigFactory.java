package com.zomato.automation.config;

import org.aeonbits.owner.ConfigCache;

/**
 * Thread-safe configuration factory.
 * Returns a cached singleton instance of FrameworkConfig.
 */
public final class ConfigFactory {

    private ConfigFactory() {
        // utility class
    }

    public static FrameworkConfig getConfig() {
        return ConfigCache.getOrCreate(FrameworkConfig.class);
    }

    /**
     * Returns the current execution environment.
     */
    public static String getEnvironment() {
        return getConfig().environment();
    }

    /**
     * Returns true if execution target is BrowserStack.
     */
    public static boolean isBrowserStack() {
        return "browserstack".equalsIgnoreCase(getConfig().execution());
    }

    /**
     * Returns true if execution target is local emulator.
     */
    public static boolean isLocalExecution() {
        return "local".equalsIgnoreCase(getConfig().execution());
    }
}
