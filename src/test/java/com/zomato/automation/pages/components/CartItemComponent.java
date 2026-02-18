package com.zomato.automation.pages.components;

import io.qameta.allure.Step;

/**
 * Cart item component — represents a single item row in the cart.
 */
public class CartItemComponent extends BaseComponent {

    public CartItemComponent() {
        super("cart_item");
    }

    @Step("Get item name in cart")
    public String getItemName() {
        return getText("item_name");
    }

    @Step("Get item quantity")
    public String getQuantity() {
        return getText("item_quantity");
    }

    @Step("Increment item quantity")
    public void incrementQuantity() {
        click("increment_button");
        waitForLoaders();
    }

    @Step("Decrement item quantity")
    public void decrementQuantity() {
        click("decrement_button");
        waitForLoaders();
    }

    @Step("Get item price")
    public String getPrice() {
        return getText("item_price");
    }

    @Step("Remove item from cart")
    public void removeItem() {
        decrementQuantity(); // decrement to 0 removes item
    }

    @Step("Get customization text")
    public String getCustomizationText() {
        return getText("customization_label");
    }

    @Override
    public boolean isLoaded() {
        return isDisplayed("item_name");
    }
}
