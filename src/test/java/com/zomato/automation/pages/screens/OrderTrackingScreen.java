package com.zomato.automation.pages.screens;

import com.zomato.automation.pages.BasePage;
import com.zomato.automation.waits.SmartWait;
import io.qameta.allure.Step;
import org.openqa.selenium.By;

/**
 * Order tracking screen — live order status and map.
 */
public class OrderTrackingScreen extends BasePage {

    public OrderTrackingScreen() {
        super("order_tracking");
    }

    @Step("Get current order status text")
    public String getOrderStatus() {
        return getText("order_status_text");
    }

    @Step("Get ETA text")
    public String getEta() {
        return getText("eta_text");
    }

    @Step("Get rider name")
    public String getRiderName() {
        return getText("rider_name");
    }

    @Step("Check if cancel option is available")
    public boolean isCancelAvailable() {
        return isDisplayed("cancel_order_button");
    }

    @Step("Tap cancel order")
    public void tapCancelOrder() {
        click("cancel_order_button");
        waitForLoaders();
    }

    @Step("Confirm cancellation with reason: {reason}")
    public void confirmCancellation(String reason) {
        // Select cancellation reason
        scrollToText(reason);
        click("confirm_cancel_button");
        waitForLoaders();
    }

    @Step("Tap contact support")
    public void tapContactSupport() {
        click("support_button");
        waitForLoaders();
    }

    @Step("Get order ID from screen")
    public String getOrderId() {
        return getText("order_id_text");
    }

    @Step("Check if map is displayed")
    public boolean isMapDisplayed() {
        return isDisplayed("tracking_map");
    }

    @Step("Wait for rider assignment")
    public void waitForRiderAssignment() {
        SmartWait.waitForVisible(locator("rider_name"), 60);
    }

    @Step("Check if delivered confirmation is shown")
    public boolean isDeliveredConfirmation() {
        return isDisplayed("delivered_success");
    }

    @Step("Wait for map marker to stabilize")
    public void waitForMapStable() {
        SmartWait.waitForMapMarkerStable(locator("rider_marker"));
    }

    @Override
    public boolean isLoaded() {
        waitForLoaders();
        return isDisplayed("order_status_text");
    }
}
