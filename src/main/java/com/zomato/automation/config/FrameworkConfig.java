package com.zomato.automation.config;

import org.aeonbits.owner.Config;
import org.aeonbits.owner.Config.LoadPolicy;
import org.aeonbits.owner.Config.LoadType;
import org.aeonbits.owner.Config.Sources;

/**
 * Central configuration interface using Owner library.
 * Loads from system properties first, then environment variables, then config files.
 * Environment-specific overrides: config-{env}.properties takes precedence.
 */
@LoadPolicy(LoadType.MERGE)
@Sources({
        "system:properties",
        "system:env",
        "classpath:config/config-${env}.properties",
        "classpath:config/config.properties"
})
public interface FrameworkConfig extends Config {

    // ─── Environment ────────────────────────────────────────────
    @Key("env")
    @DefaultValue("qa")
    String environment();

    @Key("platform")
    @DefaultValue("android")
    String platform();

    @Key("execution")
    @DefaultValue("local")
    String execution();

    // ─── Appium Server ──────────────────────────────────────────
    @Key("appium.server.url")
    @DefaultValue("http://127.0.0.1:4723")
    String appiumServerUrl();

    @Key("appium.server.startup.timeout")
    @DefaultValue("60")
    int appiumStartupTimeout();

    // ─── App Configuration ──────────────────────────────────────
    @Key("app.package")
    @DefaultValue("com.application.zomato")
    String appPackage();

    @Key("app.activity")
    @DefaultValue("com.application.zomato.home.SplashActivity")
    String appActivity();

    @Key("app.path")
    String appPath();

    @Key("app.wait.activity")
    @DefaultValue("com.application.zomato.*")
    String appWaitActivity();

    // ─── Device ─────────────────────────────────────────────────
    @Key("device.name")
    @DefaultValue("emulator-5554")
    String deviceName();

    @Key("device.udid")
    String deviceUdid();

    @Key("platform.version")
    @DefaultValue("14")
    String platformVersion();

    @Key("automation.name")
    @DefaultValue("UiAutomator2")
    String automationName();

    // ─── BrowserStack ───────────────────────────────────────────
    @Key("browserstack.username")
    String browserStackUsername();

    @Key("browserstack.accesskey")
    String browserStackAccessKey();

    @Key("browserstack.app.url")
    String browserStackAppUrl();

    @Key("browserstack.server")
    @DefaultValue("hub.browserstack.com")
    String browserStackServer();

    @Key("browserstack.device")
    @DefaultValue("Samsung Galaxy S23")
    String browserStackDevice();

    @Key("browserstack.os.version")
    @DefaultValue("13.0")
    String browserStackOsVersion();

    @Key("browserstack.project")
    @DefaultValue("Zomato Automation")
    String browserStackProject();

    @Key("browserstack.build")
    @DefaultValue("Build-1.0")
    String browserStackBuild();

    @Key("browserstack.network.logs")
    @DefaultValue("true")
    boolean browserStackNetworkLogs();

    // ─── Timeouts ───────────────────────────────────────────────
    @Key("timeout.implicit")
    @DefaultValue("10")
    int implicitWait();

    @Key("timeout.explicit")
    @DefaultValue("30")
    int explicitWait();

    @Key("timeout.page.load")
    @DefaultValue("60")
    int pageLoadTimeout();

    @Key("timeout.polling.interval")
    @DefaultValue("500")
    int pollingInterval();

    @Key("timeout.api.response")
    @DefaultValue("15")
    int apiResponseTimeout();

    // ─── API ────────────────────────────────────────────────────
    @Key("api.base.url")
    @DefaultValue("https://api.zomato.com/v2")
    String apiBaseUrl();

    @Key("api.auth.token")
    String apiAuthToken();

    // ─── Retry ──────────────────────────────────────────────────
    @Key("retry.max.count")
    @DefaultValue("2")
    int retryMaxCount();

    @Key("retry.session.recovery")
    @DefaultValue("true")
    boolean retrySessionRecovery();

    // ─── Reporting ──────────────────────────────────────────────
    @Key("screenshot.on.failure")
    @DefaultValue("true")
    boolean screenshotOnFailure();

    @Key("screenshot.on.pass")
    @DefaultValue("false")
    boolean screenshotOnPass();

    @Key("pagesource.on.failure")
    @DefaultValue("true")
    boolean pageSourceOnFailure();

    // ─── Parallel Execution ─────────────────────────────────────
    @Key("parallel.thread.count")
    @DefaultValue("5")
    int parallelThreadCount();
}
