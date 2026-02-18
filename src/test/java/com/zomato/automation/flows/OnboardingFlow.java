package com.zomato.automation.flows;

import com.zomato.automation.models.DeliveryAddress;
import com.zomato.automation.models.TestUser;
import com.zomato.automation.pages.screens.*;
import com.zomato.automation.reporting.StepLogger;
import io.qameta.allure.Step;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Flow: App launch → Login → Location setup → Home screen.
 * Orchestrates the complete onboarding sequence.
 */
public class OnboardingFlow {

    private static final Logger log = LogManager.getLogger(OnboardingFlow.class);

    private final LoginScreen loginScreen;
    private final LocationScreen locationScreen;
    private final HomeScreen homeScreen;

    public OnboardingFlow() {
        this.loginScreen = new LoginScreen();
        this.locationScreen = new LocationScreen();
        this.homeScreen = new HomeScreen();
    }

    @Step("Complete onboarding: Login → Location → Home")
    public HomeScreen completeOnboarding(TestUser user) {
        StepLogger.stepStart("Complete onboarding flow");

        login(user);
        setupLocation(user.getAddress());

        if (homeScreen.isLoaded()) {
            StepLogger.stepSuccess("Onboarding completed — Home screen loaded");
        }
        return homeScreen;
    }

    @Step("Login with user: {user.phoneNumber}")
    public void login(TestUser user) {
        StepLogger.stepStart("Login with phone: " + user.getPhoneNumber());

        if (loginScreen.isLoaded()) {
            loginScreen.loginWithOtp(user.getPhoneNumber(), "1234"); // test OTP
            StepLogger.stepSuccess("Login successful");
        } else {
            log.info("Login screen not displayed — user may already be logged in");
        }
    }

    @Step("Setup delivery location")
    public void setupLocation(DeliveryAddress address) {
        StepLogger.stepStart("Setup delivery location");

        if (locationScreen.isLoaded()) {
            locationScreen.grantLocationPermission();
            locationScreen.searchAddress(address.getAddressLine1());
            locationScreen.confirmLocation();
            StepLogger.stepSuccess("Location set: " + address.getCity());
        } else {
            log.info("Location screen not displayed — location may already be set");
        }
    }

    @Step("Skip login and detect location")
    public HomeScreen quickStart() {
        StepLogger.stepStart("Quick start — skip login, detect location");

        if (loginScreen.isLoaded()) {
            loginScreen.skipLogin();
        }

        if (locationScreen.isLoaded()) {
            locationScreen.detectCurrentLocation();
            locationScreen.confirmLocation();
        }

        StepLogger.stepSuccess("Quick start completed");
        return homeScreen;
    }
}
