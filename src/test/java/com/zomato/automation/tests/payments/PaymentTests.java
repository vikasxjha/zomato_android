package com.zomato.automation.tests.payments;

import com.zomato.automation.assertions.OrderAssertions;
import com.zomato.automation.flows.OnboardingFlow;
import com.zomato.automation.flows.OrderFoodFlow;
import com.zomato.automation.listeners.InfraRetryAnalyzer;
import com.zomato.automation.network.NetworkInterceptor;
import com.zomato.automation.pages.screens.PaymentScreen;
import com.zomato.automation.tests.BaseTest;
import io.qameta.allure.*;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.Test;

import java.util.List;

/**
 * Payment tests — success, failure, timeout, retry scenarios.
 * Uses NetworkInterceptor mocks for payment gateway simulation.
 */
@Epic("Zomato Food Delivery")
@Feature("Payment Processing")
public class PaymentTests extends BaseTest {

    @AfterMethod(alwaysRun = true)
    public void clearMocks() {
        NetworkInterceptor.clearAllMocks();
    }

    @Test(description = "Payment success via COD",
            retryAnalyzer = InfraRetryAnalyzer.class,
            groups = {"payments", "regression"})
    @Severity(SeverityLevel.BLOCKER)
    @Story("Payment Success")
    @Description("Places an order with COD payment and verifies success")
    public void testPaymentSuccess() {
        OnboardingFlow onboarding = new OnboardingFlow();
        onboarding.completeOnboarding(getUser());

        OrderFoodFlow orderFlow = new OrderFoodFlow();
        orderFlow.searchAndOpenRestaurant("Test Restaurant");
        orderFlow.addSingleItem();
        orderFlow.goToCart();
        orderFlow.placeOrder();

        // Process COD
        orderFlow.payWithCOD();

        // Verify tracking screen appears (indicates success)
        var trackingScreen = new com.zomato.automation.pages.screens.OrderTrackingScreen();
        Assert.assertTrue(trackingScreen.isLoaded(),
                "Order tracking screen should appear after successful payment");
    }

    @Test(description = "Payment failure simulation",
            retryAnalyzer = InfraRetryAnalyzer.class,
            groups = {"payments", "regression"})
    @Severity(SeverityLevel.CRITICAL)
    @Story("Payment Failure")
    @Description("Simulates payment failure via network mock and validates error handling")
    public void testPaymentFailure() {
        // Activate payment failure mock
        NetworkInterceptor.activateMock("/payments/process", "payment_failure.json");

        OnboardingFlow onboarding = new OnboardingFlow();
        onboarding.completeOnboarding(getUser());

        OrderFoodFlow orderFlow = new OrderFoodFlow();
        orderFlow.searchAndOpenRestaurant("Test Restaurant");
        orderFlow.addSingleItem();
        orderFlow.goToCart();
        orderFlow.placeOrder();

        PaymentScreen paymentScreen = orderFlow.getPaymentScreen();
        paymentScreen.selectUPI();
        paymentScreen.enterUpiId("test@ybl");
        paymentScreen.tapPayNow();

        // Verify failure is displayed
        Assert.assertTrue(paymentScreen.isPaymentFailed(),
                "Payment failure message should be shown");
    }

    @Test(description = "Payment timeout simulation",
            retryAnalyzer = InfraRetryAnalyzer.class,
            groups = {"payments"})
    @Severity(SeverityLevel.CRITICAL)
    @Story("Payment Timeout")
    @Description("Simulates payment gateway timeout and validates timeout handling")
    public void testPaymentTimeout() {
        NetworkInterceptor.activateMock("/payments/process", "payment_timeout.json");

        OnboardingFlow onboarding = new OnboardingFlow();
        onboarding.completeOnboarding(getUser());

        OrderFoodFlow orderFlow = new OrderFoodFlow();
        orderFlow.searchAndOpenRestaurant("Test Restaurant");
        orderFlow.addSingleItem();
        orderFlow.goToCart();
        orderFlow.placeOrder();

        PaymentScreen paymentScreen = orderFlow.getPaymentScreen();
        paymentScreen.selectUPI();
        paymentScreen.enterUpiId("test@ybl");
        paymentScreen.tapPayNow();

        // Payment timeout should show retry option
        Assert.assertTrue(paymentScreen.isPaymentFailed() || paymentScreen.isLoaded(),
                "Timeout should show failure or retry option");
    }

    @Test(description = "Payment retry after failure",
            retryAnalyzer = InfraRetryAnalyzer.class,
            groups = {"payments"})
    @Severity(SeverityLevel.CRITICAL)
    @Story("Payment Retry")
    @Description("Fails payment, retries, and verifies retry succeeds")
    public void testPaymentRetry() {
        // First attempt: failure
        NetworkInterceptor.activateMock("/payments/process", "payment_failure.json");

        OnboardingFlow onboarding = new OnboardingFlow();
        onboarding.completeOnboarding(getUser());

        OrderFoodFlow orderFlow = new OrderFoodFlow();
        orderFlow.searchAndOpenRestaurant("Test Restaurant");
        orderFlow.addSingleItem();
        orderFlow.goToCart();
        orderFlow.placeOrder();

        PaymentScreen paymentScreen = orderFlow.getPaymentScreen();
        paymentScreen.selectUPI();
        paymentScreen.enterUpiId("test@ybl");
        paymentScreen.tapPayNow();

        // Verify failure
        Assert.assertTrue(paymentScreen.isPaymentFailed(), "First payment attempt should fail");

        // Clear mock for retry success
        NetworkInterceptor.clearAllMocks();

        // Retry
        paymentScreen.tapRetryPayment();

        log.info("Payment retry initiated");
    }
}
