package com.zomato.automation.pages.components;

import io.qameta.allure.Step;
import org.openqa.selenium.WebElement;

import java.util.List;

/**
 * Reusable component: Restaurant card in list/search results.
 * Used by RestaurantListScreen and SearchResultsScreen.
 */
public class RestaurantCardComponent extends BaseComponent {

    public RestaurantCardComponent() {
        super("restaurant_card");
    }

    @Step("Get restaurant name from card")
    public String getRestaurantName() {
        return getText("restaurant_name");
    }

    @Step("Get restaurant rating")
    public String getRating() {
        return getText("rating_text");
    }

    @Step("Get delivery time estimate")
    public String getDeliveryTime() {
        return getText("delivery_time");
    }

    @Step("Get cost for two")
    public String getCostForTwo() {
        return getText("cost_for_two");
    }

    @Step("Get cuisine type")
    public String getCuisine() {
        return getText("cuisine_text");
    }

    @Step("Check if restaurant is promoted")
    public boolean isPromoted() {
        return isDisplayed("promoted_label");
    }

    @Step("Check if restaurant offers free delivery")
    public boolean hasFreeDelivery() {
        return isDisplayed("free_delivery_badge");
    }

    @Step("Tap on restaurant card")
    public void tapCard() {
        click("restaurant_card_container");
        waitForLoaders();
    }

    @Override
    public boolean isLoaded() {
        return isDisplayed("restaurant_card_container");
    }
}
