package com.zomato.automation.pages.screens;

import com.zomato.automation.pages.BasePage;
import io.qameta.allure.Step;

/**
 * Location permission and detection screen.
 */
public class LocationScreen extends BasePage {

    public LocationScreen() {
        super("location_screen");
    }

    @Step("Grant location permission")
    public void grantLocationPermission() {
        if (isDisplayed("allow_location_button")) {
            click("allow_location_button");
            waitForLoaders();
        }
    }

    @Step("Detect current location")
    public void detectCurrentLocation() {
        click("detect_location_button");
        waitForLoaders();
        waitForApiIdle();
    }

    @Step("Search and select address: {address}")
    public void searchAddress(String address) {
        click("search_location_input");
        type("search_location_input", address);
        waitForLoaders();
        // Select first result
        click("location_result_first");
        waitForLoaders();
    }

    @Step("Confirm location")
    public void confirmLocation() {
        click("confirm_location_button");
        waitForLoaders();
    }

    @Step("Get detected location text")
    public String getDetectedLocation() {
        return getText("detected_location_text");
    }

    @Override
    public boolean isLoaded() {
        return isDisplayed("detect_location_button")
                || isDisplayed("search_location_input");
    }
}
