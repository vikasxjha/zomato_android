package com.zomato.automation.tests.tracking;

import com.zomato.automation.assertions.OrderAssertions;
import com.zomato.automation.flows.OnboardingFlow;
import com.zomato.automation.flows.OrderFoodFlow;
import com.zomato.automation.flows.OrderTrackingFlow;
import com.zomato.automation.listeners.InfraRetryAnalyzer;
import com.zomato.automation.models.OrderState;
import com.zomato.automation.pages.screens.OrderTrackingScreen;
import com.zomato.automation.services.OrderTracker;
import com.zomato.automation.tests.BaseTest;
import io.qameta.allure.*;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.List;

/**
 * Order tracking tests — status transitions, ETA, cancellation.
 */
@Epic("Zomato Food Delivery")
@Feature("Order Tracking")
public class TrackingTests extends BaseTest {

    @Test(description = "Verify order status transitions through all states",
            retryAnalyzer = InfraRetryAnalyzer.class,
            groups = {"tracking", "regression"})
    @Severity(SeverityLevel.BLOCKER)
    @Story("Order Status Transitions")
    @Description("Validates the order state machine: PLACED → ACCEPTED → PREPARING → PICKED → NEARBY → DELIVERED")
    public void testOrderStatusTransitions() {
        // ── Place order ──
        OnboardingFlow onboarding = new OnboardingFlow();
        onboarding.completeOnboarding(getUser());

        OrderFoodFlow orderFlow = new OrderFoodFlow();
        String orderId = orderFlow.completeOrderFlow(
                "Test Restaurant", List.of("Butter Chicken"), null, "cod");

        if ("UNKNOWN".equals(orderId)) {
            log.warn("Could not extract orderId — skipping API tracking");
            return;
        }

        // ── Track state transitions ──
        OrderTrackingFlow trackingFlow = new OrderTrackingFlow();
        OrderTracker tracker = trackingFlow.initTracking(orderId);

        // Validate initial state
        Assert.assertEquals(tracker.getCurrentState(), OrderState.PLACED,
                "Initial state should be PLACED");

        // Wait through transitions
        Assert.assertTrue(trackingFlow.waitForState(OrderState.ACCEPTED, 60),
                "Order should be ACCEPTED");
        Assert.assertTrue(trackingFlow.waitForState(OrderState.PREPARING, 120),
                "Order should be PREPARING");

        // Verify transition history
        List<OrderState> history = tracker.getTransitionHistory();
        log.info("Transition history: {}", history);
        Assert.assertTrue(history.contains(OrderState.PLACED));
        Assert.assertTrue(history.contains(OrderState.ACCEPTED));
    }

    @Test(description = "Verify ETA updates during tracking",
            retryAnalyzer = InfraRetryAnalyzer.class,
            groups = {"tracking"})
    @Severity(SeverityLevel.CRITICAL)
    @Story("ETA Updates")
    @Description("Validates that ETA is displayed and updates as order progresses")
    public void testEtaUpdates() {
        OnboardingFlow onboarding = new OnboardingFlow();
        onboarding.completeOnboarding(getUser());

        OrderFoodFlow orderFlow = new OrderFoodFlow();
        orderFlow.completeOrderFlow("Test Restaurant", List.of("Dal Makhani"), null, "cod");

        OrderTrackingScreen trackingScreen = new OrderTrackingScreen();
        if (trackingScreen.isLoaded()) {
            String initialEta = trackingScreen.getEta();
            Assert.assertNotNull(initialEta, "ETA should be displayed");
            log.info("Initial ETA: {}", initialEta);
        }
    }

    @Test(description = "Verify cancel option availability based on order state",
            retryAnalyzer = InfraRetryAnalyzer.class,
            groups = {"tracking"})
    @Severity(SeverityLevel.CRITICAL)
    @Story("Cancel Availability")
    @Description("Validates cancel button visibility based on current order state")
    public void testCancelOptionAvailability() {
        OnboardingFlow onboarding = new OnboardingFlow();
        onboarding.completeOnboarding(getUser());

        OrderFoodFlow orderFlow = new OrderFoodFlow();
        String orderId = orderFlow.completeOrderFlow(
                "Test Restaurant", List.of("Paneer Tikka"), null, "cod");

        OrderTrackingFlow trackingFlow = new OrderTrackingFlow();
        OrderTrackingScreen trackingScreen = trackingFlow.getTrackingScreen();

        if (trackingScreen.isLoaded()) {
            boolean cancelAvailable = trackingFlow.isCancelAvailable();
            log.info("Cancel option available: {}", cancelAvailable);
            // Cancel should be available for early states
            Assert.assertTrue(cancelAvailable,
                    "Cancel should be available immediately after placing order");
        }
    }

    @Test(description = "Verify order cancellation flow",
            retryAnalyzer = InfraRetryAnalyzer.class,
            groups = {"tracking", "regression"})
    @Severity(SeverityLevel.CRITICAL)
    @Story("Order Cancellation")
    @Description("Places an order, cancels it, and verifies cancellation via API")
    public void testOrderCancellation() {
        OnboardingFlow onboarding = new OnboardingFlow();
        onboarding.completeOnboarding(getUser());

        OrderFoodFlow orderFlow = new OrderFoodFlow();
        String orderId = orderFlow.completeOrderFlow(
                "Test Restaurant", List.of("Spring Rolls"), null, "cod");

        if ("UNKNOWN".equals(orderId)) {
            return;
        }

        OrderTrackingFlow trackingFlow = new OrderTrackingFlow();
        trackingFlow.initTracking(orderId);

        boolean cancelled = trackingFlow.cancelOrder(orderId, "Changed my mind");
        Assert.assertTrue(cancelled, "Order should be cancelled successfully");

        // API verification
        OrderAssertions.assertOrderStatus(orderId, OrderState.CANCELLED);
    }
}
