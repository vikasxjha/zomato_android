package com.zomato.automation.pages.screens;

import com.zomato.automation.pages.BasePage;
import io.qameta.allure.Step;

/**
 * Restaurant menu screen — browse and add items.
 */
public class RestaurantMenuScreen extends BasePage {

    public RestaurantMenuScreen() {
        super("restaurant_menu");
    }

    @Step("Get restaurant name")
    public String getRestaurantName() {
        return getText("restaurant_name");
    }

    @Step("Get restaurant rating")
    public String getRating() {
        return getText("restaurant_rating");
    }

    @Step("Get delivery time")
    public String getDeliveryTime() {
        return getText("delivery_time");
    }

    @Step("Add first item from menu")
    public void addFirstItem() {
        click("first_add_button");
        waitForLoaders();
        handleCustomizationPopup();
    }

    @Step("Add item by name: {itemName}")
    public void addItemByName(String itemName) {
        scrollToText(itemName);
        // Find ADD button adjacent to the item
        click("add_button");
        waitForLoaders();
        handleCustomizationPopup();
    }

    @Step("Handle customization popup if present")
    public void handleCustomizationPopup() {
        if (isDisplayed("customization_popup")) {
            log.info("Customization popup detected, selecting defaults");
            // Select first customization option
            if (isDisplayed("first_customization_option")) {
                click("first_customization_option");
            }
            click("add_item_confirm_button");
            waitForLoaders();
        }
    }

    @Step("Tap view cart button")
    public void tapViewCart() {
        click("view_cart_button");
        waitForLoaders();
    }

    @Step("Get cart count badge")
    public String getCartCount() {
        return getText("cart_count_badge");
    }

    @Step("Check if menu is veg only")
    public boolean isVegOnlyToggled() {
        return isDisplayed("veg_toggle_active");
    }

    @Step("Toggle veg only filter")
    public void toggleVegOnly() {
        click("veg_toggle");
        waitForLoaders();
    }

    @Step("Search menu for: {query}")
    public void searchMenu(String query) {
        click("menu_search_button");
        type("menu_search_input", query);
        waitForLoaders();
    }

    @Override
    public boolean isLoaded() {
        waitForLoaders();
        return isDisplayed("restaurant_name");
    }
}
