package com.zomato.automation.pages.screens;

import com.zomato.automation.pages.BasePage;
import io.qameta.allure.Step;

/**
 * Home / restaurant listing screen.
 */
public class HomeScreen extends BasePage {

    public HomeScreen() {
        super("home_screen");
    }

    @Step("Tap search bar")
    public void tapSearch() {
        click("search_bar");
    }

    @Step("Get current location label")
    public String getLocationLabel() {
        return getText("location_label");
    }

    @Step("Tap on first restaurant")
    public void tapFirstRestaurant() {
        click("first_restaurant_card");
        waitForLoaders();
    }

    @Step("Scroll to restaurant: {restaurantName}")
    public void scrollToRestaurant(String restaurantName) {
        scrollToText(restaurantName);
    }

    @Step("Tap on a specific filter: {filterName}")
    public void tapFilter(String filterName) {
        scrollToText(filterName);
        waitForLoaders();
    }

    @Step("Check if home screen is loaded")
    @Override
    public boolean isLoaded() {
        waitForLoaders();
        return isDisplayed("search_bar");
    }
}
