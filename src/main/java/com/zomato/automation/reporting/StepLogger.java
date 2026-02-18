package com.zomato.automation.reporting;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Structured step logger for test execution.
 * Logs step start, success, failure with consistent formatting.
 */
public final class StepLogger {

    private static final Logger log = LogManager.getLogger("TestExecution");

    private StepLogger() {
    }

    public static void stepStart(String stepName) {
        log.info("──▶ STEP START: {}", stepName);
        AllureReportManager.step(stepName);
    }

    public static void stepSuccess(String stepName) {
        log.info("  ✓ STEP PASS : {}", stepName);
    }

    public static void stepFail(String stepName, String reason) {
        log.error("  ✗ STEP FAIL : {} | Reason: {}", stepName, reason);
    }

    public static void testStart(String testName) {
        log.info("╔══════════════════════════════════════════════════════════");
        log.info("║ TEST START: {}", testName);
        log.info("╚══════════════════════════════════════════════════════════");
    }

    public static void testPass(String testName) {
        log.info("╔══════════════════════════════════════════════════════════");
        log.info("║ TEST PASSED: {}", testName);
        log.info("╚══════════════════════════════════════════════════════════");
    }

    public static void testFail(String testName, Throwable cause) {
        log.error("╔══════════════════════════════════════════════════════════");
        log.error("║ TEST FAILED: {}", testName);
        log.error("║ Cause: {}", cause.getMessage());
        log.error("╚══════════════════════════════════════════════════════════");
    }

    public static void testSkip(String testName, String reason) {
        log.warn("╔══════════════════════════════════════════════════════════");
        log.warn("║ TEST SKIPPED: {} | Reason: {}", testName, reason);
        log.warn("╚══════════════════════════════════════════════════════════");
    }

    public static void apiCall(String method, String endpoint, int statusCode) {
        log.info("  ↔ API {} {} → {}", method, endpoint, statusCode);
    }

    public static void driverAction(String action, String target) {
        log.debug("  ⊙ DRIVER: {} → {}", action, target);
    }

    public static void info(String message, Object... args) {
        log.info("  ℹ {}", String.format(message.replace("{}", "%s"), args));
    }
}
