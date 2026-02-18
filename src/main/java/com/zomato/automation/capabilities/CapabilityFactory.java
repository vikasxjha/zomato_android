package com.zomato.automation.capabilities;

import com.zomato.automation.config.ConfigFactory;
import com.zomato.automation.config.FrameworkConfig;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.remote.DesiredCapabilities;

import java.util.HashMap;
import java.util.Map;

/**
 * Factory that builds DesiredCapabilities based on execution target.
 * Delegates to LocalCapabilities or BrowserStackCapabilities.
 */
public final class CapabilityFactory {

    private static final Logger log = LogManager.getLogger(CapabilityFactory.class);

    private CapabilityFactory() {
    }

    public static DesiredCapabilities buildCapabilities() {
        FrameworkConfig config = ConfigFactory.getConfig();

        if (ConfigFactory.isBrowserStack()) {
            log.info("Building BrowserStack capabilities");
            return buildBrowserStackCapabilities(config);
        }

        log.info("Building local emulator capabilities");
        return buildLocalCapabilities(config);
    }

    private static DesiredCapabilities buildLocalCapabilities(FrameworkConfig config) {
        DesiredCapabilities caps = new DesiredCapabilities();

        caps.setCapability("platformName", "Android");
        caps.setCapability("appium:automationName", config.automationName());
        caps.setCapability("appium:deviceName", config.deviceName());
        caps.setCapability("appium:platformVersion", config.platformVersion());

        // App capabilities
        if (config.appPath() != null && !config.appPath().isEmpty()) {
            caps.setCapability("appium:app", config.appPath());
        } else {
            caps.setCapability("appium:appPackage", config.appPackage());
            caps.setCapability("appium:appActivity", config.appActivity());
        }
        caps.setCapability("appium:appWaitActivity", config.appWaitActivity());

        // UiAutomator2 specific
        caps.setCapability("appium:noReset", true);
        caps.setCapability("appium:fullReset", false);
        caps.setCapability("appium:autoGrantPermissions", true);
        caps.setCapability("appium:newCommandTimeout", 300);
        caps.setCapability("appium:uiautomator2ServerInstallTimeout", 60000);
        caps.setCapability("appium:adbExecTimeout", 60000);

        // Performance
        caps.setCapability("appium:skipServerInstallation", false);
        caps.setCapability("appium:disableWindowAnimation", true);

        if (config.deviceUdid() != null && !config.deviceUdid().isEmpty()) {
            caps.setCapability("appium:udid", config.deviceUdid());
        }

        return caps;
    }

    private static DesiredCapabilities buildBrowserStackCapabilities(FrameworkConfig config) {
        DesiredCapabilities caps = new DesiredCapabilities();

        caps.setCapability("platformName", "Android");
        caps.setCapability("appium:automationName", config.automationName());

        // BrowserStack specific
        Map<String, Object> bstackOptions = new HashMap<>();
        bstackOptions.put("projectName", config.browserStackProject());
        bstackOptions.put("buildName", config.browserStackBuild());
        bstackOptions.put("sessionName", "Zomato Test - " + Thread.currentThread().getName());
        bstackOptions.put("deviceName", config.browserStackDevice());
        bstackOptions.put("osVersion", config.browserStackOsVersion());
        bstackOptions.put("appUrl", config.browserStackAppUrl());
        bstackOptions.put("networkLogs", config.browserStackNetworkLogs());
        bstackOptions.put("debug", true);
        bstackOptions.put("video", true);
        bstackOptions.put("networkProfile", "4g-lte-good");
        bstackOptions.put("deviceLogs", true);
        bstackOptions.put("appiumVersion", "2.6.0");
        bstackOptions.put("idleTimeout", 300);

        caps.setCapability("bstack:options", bstackOptions);

        // App capabilities
        caps.setCapability("appium:appPackage", config.appPackage());
        caps.setCapability("appium:appActivity", config.appActivity());
        caps.setCapability("appium:appWaitActivity", config.appWaitActivity());
        caps.setCapability("appium:noReset", true);
        caps.setCapability("appium:autoGrantPermissions", true);

        return caps;
    }
}
