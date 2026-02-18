package com.zomato.automation.tests.smoke;

import com.zomato.automation.flows.OnboardingFlow;
import com.zomato.automation.flows.OrderFoodFlow;
import com.zomato.automation.listeners.InfraRetryAnalyzer;
import com.zomato.automation.pages.screens.HomeScreen;
import com.zomato.automation.pages.screens.RestaurantMenuScreen;
import com.zomato.automation.tests.BaseTest;
import io.qameta.allure.*;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Smoke tests — minimal sanity checks.
 * Verifies app launch, location, restaurant open, single item add.
 */
@Epic("Zomato Food Delivery")
@Feature("Smoke Tests")
public class SmokeTests extends BaseTest {

    @Test(description = "Verify app launches and splash screen loads",
            retryAnalyzer = InfraRetryAnalyzer.class,
            groups = {"smoke"})
    @Severity(SeverityLevel.BLOCKER)
    @Story("App Launch")
    @Description("Validates that the Zomato app launches successfully and displays the initial screen")
    public void testAppLaunch() {
        log.info("Verifying app launch");

        OnboardingFlow onboarding = new OnboardingFlow();
        HomeScreen homeScreen = onboarding.quickStart();

        Assert.assertTrue(homeScreen.isLoaded(), "Home screen should be loaded after app launch");
    }

    @Test(description = "Verify location detection works",
            retryAnalyzer = InfraRetryAnalyzer.class,
            groups = {"smoke"})
    @Severity(SeverityLevel.BLOCKER)
    @Story("Location Detection")
    @Description("Validates that the app can detect current location and display it")
    public void testDetectLocation() {
        OnboardingFlow onboarding = new OnboardingFlow();
        HomeScreen homeScreen = onboarding.quickStart();

        String locationLabel = homeScreen.getLocationLabel();
        Assert.assertNotNull(locationLabel, "Location label should not be null");
        Assert.assertFalse(locationLabel.isEmpty(), "Location label should not be empty");
        log.info("Detected location: {}", locationLabel);
    }

    @Test(description = "Verify restaurant can be opened from home screen",
            retryAnalyzer = InfraRetryAnalyzer.class,
            groups = {"smoke"})
    @Severity(SeverityLevel.CRITICAL)
    @Story("Open Restaurant")
    @Description("Opens the first restaurant from home screen and verifies menu loads")
    public void testOpenRestaurant() {
        OnboardingFlow onboarding = new OnboardingFlow();
        HomeScreen homeScreen = onboarding.quickStart();

        homeScreen.tapFirstRestaurant();

        RestaurantMenuScreen menuScreen = new RestaurantMenuScreen();
        Assert.assertTrue(menuScreen.isLoaded(), "Restaurant menu should be loaded");

        String name = menuScreen.getRestaurantName();
        Assert.assertNotNull(name, "Restaurant name should be displayed");
        log.info("Opened restaurant: {}", name);
    }

    @Test(description = "Verify single item can be added to cart",
            retryAnalyzer = InfraRetryAnalyzer.class,
            groups = {"smoke"})
    @Severity(SeverityLevel.CRITICAL)
    @Story("Add Item")
    @Description("Opens a restaurant, adds a single item, and verifies cart count")
    public void testAddSingleItem() {
        OnboardingFlow onboarding = new OnboardingFlow();
        onboarding.quickStart();

        OrderFoodFlow orderFlow = new OrderFoodFlow();
        orderFlow.searchAndOpenRestaurant("Biryani");
        orderFlow.addSingleItem();

        String cartCount = orderFlow.getMenuScreen().getCartCount();
        Assert.assertNotNull(cartCount, "Cart count badge should be visible");
        log.info("Cart count after adding item: {}", cartCount);
    }
}
