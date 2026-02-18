package com.zomato.automation.flows;

import com.zomato.automation.api.OrderApiService;
import com.zomato.automation.models.OrderState;
import com.zomato.automation.pages.screens.OrderTrackingScreen;
import com.zomato.automation.reporting.StepLogger;
import com.zomato.automation.services.OrderTracker;
import io.qameta.allure.Step;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Flow: Order tracking — status transitions, cancellation, support.
 */
public class OrderTrackingFlow {

    private static final Logger log = LogManager.getLogger(OrderTrackingFlow.class);

    private final OrderTrackingScreen trackingScreen;
    private OrderTracker orderTracker;

    public OrderTrackingFlow() {
        this.trackingScreen = new OrderTrackingScreen();
    }

    @Step("Initialize order tracking for order: {orderId}")
    public OrderTracker initTracking(String orderId) {
        StepLogger.stepStart("Init tracking for order: " + orderId);
        this.orderTracker = new OrderTracker(orderId);
        StepLogger.stepSuccess("Tracker initialized. Current state: " + orderTracker.getCurrentState());
        return orderTracker;
    }

    @Step("Track order until delivered")
    public boolean trackUntilDelivered(int timeoutPerState) {
        StepLogger.stepStart("Tracking order until delivery");
        boolean result = orderTracker.validateFullDeliveryFlow(timeoutPerState);
        if (result) {
            StepLogger.stepSuccess("Order delivered successfully");
        } else {
            StepLogger.stepFail("Track delivery", "Order not delivered within timeout");
        }
        return result;
    }

    @Step("Wait for order to reach state: {expectedState}")
    public boolean waitForState(OrderState expectedState, int timeout) {
        return orderTracker.waitForState(expectedState, timeout);
    }

    @Step("Cancel order: {orderId}")
    public boolean cancelOrder(String orderId, String reason) {
        StepLogger.stepStart("Cancel order: " + orderId);

        if (!trackingScreen.isCancelAvailable()) {
            StepLogger.stepFail("Cancel order", "Cancel option not available");
            return false;
        }

        trackingScreen.tapCancelOrder();
        trackingScreen.confirmCancellation(reason);

        // Verify via API
        boolean cancelled = OrderApiService.verifyOrderStatus(orderId, OrderState.CANCELLED);
        if (cancelled) {
            StepLogger.stepSuccess("Order cancelled successfully");
        } else {
            StepLogger.stepFail("Cancel order", "API still shows non-cancelled state");
        }
        return cancelled;
    }

    @Step("Contact support for order: {orderId}")
    public void contactSupport(String orderId) {
        StepLogger.stepStart("Contact support for order: " + orderId);
        trackingScreen.tapContactSupport();
        StepLogger.stepSuccess("Support screen opened");
    }

    @Step("Get current ETA from UI")
    public String getCurrentEta() {
        return trackingScreen.getEta();
    }

    @Step("Verify cancel availability on tracking screen")
    public boolean isCancelAvailable() {
        return trackingScreen.isCancelAvailable();
    }

    public OrderTracker getOrderTracker() {
        return orderTracker;
    }

    public OrderTrackingScreen getTrackingScreen() {
        return trackingScreen;
    }
}
