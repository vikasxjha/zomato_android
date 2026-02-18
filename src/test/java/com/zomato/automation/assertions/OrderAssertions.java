package com.zomato.automation.assertions;

import com.zomato.automation.api.OrderApiService;
import com.zomato.automation.models.OrderState;
import com.zomato.automation.reporting.AllureReportManager;
import com.zomato.automation.reporting.StepLogger;
import io.qameta.allure.Step;
import io.restassured.response.Response;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.Assert;
import org.testng.asserts.SoftAssert;

/**
 * Domain-specific assertions for order workflows.
 * Combines UI assertions with API backend validation.
 */
public final class OrderAssertions {

    private static final Logger log = LogManager.getLogger(OrderAssertions.class);

    private OrderAssertions() {
    }

    // ─── Order Status Assertions ────────────────────────────────

    @Step("Assert order {orderId} status is {expectedState}")
    public static void assertOrderStatus(String orderId, OrderState expectedState) {
        OrderState actual = OrderApiService.getOrderState(orderId);
        log.info("Asserting order {} status: expected={}, actual={}", orderId, expectedState, actual);
        Assert.assertEquals(actual, expectedState,
                String.format("Order %s status mismatch", orderId));
        StepLogger.stepSuccess("Order status verified: " + expectedState);
    }

    @Step("Assert order {orderId} is placed successfully")
    public static void assertOrderPlaced(String orderId) {
        Response response = OrderApiService.getOrderById(orderId);
        Assert.assertEquals(response.statusCode(), 200, "Order API returned non-200");

        String status = response.jsonPath().getString("status");
        Assert.assertEquals(status.toUpperCase(), "PLACED",
                "Order status is not PLACED. Actual: " + status);

        AllureReportManager.attachApiResponse("Order Placed - " + orderId, response.asPrettyString());
        StepLogger.stepSuccess("Order placed and verified via API: " + orderId);
    }

    // ─── Pricing Assertions ─────────────────────────────────────

    @Step("Assert order pricing via API for order: {orderId}")
    public static void assertOrderPricing(String orderId, double expectedTotal) {
        Response response = OrderApiService.getOrderPricing(orderId);
        Assert.assertEquals(response.statusCode(), 200, "Pricing API returned non-200");

        double actualTotal = response.jsonPath().getDouble("total");
        double tolerance = 0.01;

        Assert.assertEquals(actualTotal, expectedTotal, tolerance,
                String.format("Pricing mismatch for order %s. Expected: %.2f, Actual: %.2f",
                        orderId, expectedTotal, actualTotal));

        AllureReportManager.attachApiResponse("Order Pricing - " + orderId, response.asPrettyString());
        StepLogger.stepSuccess(String.format("Pricing verified: ₹%.2f", actualTotal));
    }

    @Step("Assert pricing breakdown via API")
    public static void assertPricingBreakdown(String orderId, double subtotal,
                                               double deliveryFee, double discount) {
        Response response = OrderApiService.getOrderPricing(orderId);
        SoftAssert soft = new SoftAssert();

        soft.assertEquals(response.jsonPath().getDouble("subtotal"), subtotal, 0.01,
                "Subtotal mismatch");
        soft.assertEquals(response.jsonPath().getDouble("deliveryFee"), deliveryFee, 0.01,
                "Delivery fee mismatch");
        soft.assertEquals(response.jsonPath().getDouble("discount"), discount, 0.01,
                "Discount mismatch");

        soft.assertAll();
        StepLogger.stepSuccess("Pricing breakdown verified");
    }

    // ─── Coupon Assertions ──────────────────────────────────────

    @Step("Assert coupon {couponCode} is valid for restaurant {restaurantId}")
    public static void assertCouponValid(String couponCode, String restaurantId) {
        Response response = OrderApiService.validateCoupon(couponCode, restaurantId);
        Assert.assertEquals(response.statusCode(), 200, "Coupon API returned non-200");

        boolean isValid = response.jsonPath().getBoolean("valid");
        Assert.assertTrue(isValid, "Coupon " + couponCode + " is not valid");

        AllureReportManager.attachApiResponse("Coupon Validation", response.asPrettyString());
        StepLogger.stepSuccess("Coupon validated: " + couponCode);
    }

    // ─── Cart Assertions ────────────────────────────────────────

    @Step("Assert cart total displayed matches: {expectedTotal}")
    public static void assertCartTotalUI(String actualTotal, String expectedTotal) {
        // Strip currency symbols for comparison
        String cleanActual = actualTotal.replaceAll("[^0-9.]", "");
        String cleanExpected = expectedTotal.replaceAll("[^0-9.]", "");
        Assert.assertEquals(cleanActual, cleanExpected,
                String.format("Cart total mismatch: UI shows %s, expected %s", actualTotal, expectedTotal));
    }

    @Step("Assert cart item count: {expectedCount}")
    public static void assertCartItemCount(int actualCount, int expectedCount) {
        Assert.assertEquals(actualCount, expectedCount,
                String.format("Cart item count mismatch: actual=%d, expected=%d", actualCount, expectedCount));
    }

    // ─── Payment Assertions ─────────────────────────────────────

    @Step("Assert payment status: {expectedStatus}")
    public static void assertPaymentStatus(String orderId, String expectedStatus) {
        Response response = OrderApiService.getOrderById(orderId);
        String paymentStatus = response.jsonPath().getString("paymentStatus");
        Assert.assertEquals(paymentStatus.toUpperCase(), expectedStatus.toUpperCase(),
                "Payment status mismatch");
        StepLogger.stepSuccess("Payment status verified: " + expectedStatus);
    }
}
