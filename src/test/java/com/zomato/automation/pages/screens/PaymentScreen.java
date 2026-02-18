package com.zomato.automation.pages.screens;

import com.zomato.automation.pages.BasePage;
import io.qameta.allure.Step;

/**
 * Payment screen — payment method selection and processing.
 */
public class PaymentScreen extends BasePage {

    public PaymentScreen() {
        super("payment_screen");
    }

    @Step("Select payment method: {method}")
    public void selectPaymentMethod(String method) {
        scrollToText(method);
        waitForLoaders();
    }

    @Step("Select UPI payment")
    public void selectUPI() {
        click("upi_option");
        waitForLoaders();
    }

    @Step("Select Cash on Delivery")
    public void selectCOD() {
        click("cod_option");
        waitForLoaders();
    }

    @Step("Select card payment")
    public void selectCard() {
        click("card_option");
        waitForLoaders();
    }

    @Step("Enter UPI ID: {upiId}")
    public void enterUpiId(String upiId) {
        type("upi_id_input", upiId);
    }

    @Step("Tap pay now button")
    public void tapPayNow() {
        click("pay_now_button");
        waitForLoaders();
    }

    @Step("Get payment amount displayed")
    public String getPaymentAmount() {
        return getText("payment_amount");
    }

    @Step("Check if payment success is shown")
    public boolean isPaymentSuccess() {
        return isDisplayed("payment_success_icon");
    }

    @Step("Check if payment failure is shown")
    public boolean isPaymentFailed() {
        return isDisplayed("payment_failure_icon");
    }

    @Step("Tap retry payment")
    public void tapRetryPayment() {
        click("retry_payment_button");
        waitForLoaders();
    }

    @Override
    public boolean isLoaded() {
        waitForLoaders();
        return isDisplayed("pay_now_button") || isDisplayed("upi_option");
    }
}
