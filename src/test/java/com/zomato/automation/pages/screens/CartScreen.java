package com.zomato.automation.pages.screens;

import com.zomato.automation.pages.BasePage;
import io.qameta.allure.Step;

/**
 * Cart / Checkout screen.
 */
public class CartScreen extends BasePage {

    public CartScreen() {
        super("cart_screen");
    }

    @Step("Get cart total amount")
    public String getTotalAmount() {
        return getText("total_amount");
    }

    @Step("Get subtotal")
    public String getSubtotal() {
        return getText("subtotal");
    }

    @Step("Get delivery fee")
    public String getDeliveryFee() {
        return getText("delivery_fee");
    }

    @Step("Get discount amount")
    public String getDiscount() {
        return getText("discount_amount");
    }

    @Step("Get taxes and charges")
    public String getTaxes() {
        return getText("taxes_charges");
    }

    @Step("Apply coupon code: {couponCode}")
    public void applyCoupon(String couponCode) {
        click("apply_coupon_button");
        waitForLoaders();
        type("coupon_input", couponCode);
        click("apply_button");
        waitForLoaders();
    }

    @Step("Check if coupon applied successfully")
    public boolean isCouponApplied() {
        return isDisplayed("coupon_applied_label");
    }

    @Step("Get applied coupon discount")
    public String getAppliedCouponDiscount() {
        return getText("coupon_discount_value");
    }

    @Step("Remove applied coupon")
    public void removeCoupon() {
        click("remove_coupon_button");
        waitForLoaders();
    }

    @Step("Get item count in cart")
    public int getCartItemCount() {
        return getCount("cart_item_rows");
    }

    @Step("Add delivery instructions: {instructions}")
    public void addDeliveryInstructions(String instructions) {
        click("delivery_instructions_input");
        type("delivery_instructions_input", instructions);
    }

    @Step("Tap place order button")
    public void tapPlaceOrder() {
        scrollToElement("place_order_button");
        click("place_order_button");
        waitForLoaders();
    }

    @Step("Change delivery address")
    public void changeAddress() {
        click("change_address_button");
        waitForLoaders();
    }

    @Step("Get delivery address text")
    public String getDeliveryAddress() {
        return getText("delivery_address_text");
    }

    @Override
    public boolean isLoaded() {
        waitForLoaders();
        return isDisplayed("total_amount");
    }
}
