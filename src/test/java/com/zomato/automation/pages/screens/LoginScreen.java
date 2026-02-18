package com.zomato.automation.pages.screens;

import com.zomato.automation.pages.BasePage;
import io.qameta.allure.Step;

/**
 * Splash / Login screen.
 */
public class LoginScreen extends BasePage {

    public LoginScreen() {
        super("login_screen");
    }

    @Step("Enter phone number: {phoneNumber}")
    public void enterPhoneNumber(String phoneNumber) {
        click("phone_input");
        type("phone_input", phoneNumber);
    }

    @Step("Tap continue button")
    public void tapContinue() {
        click("continue_button");
        waitForLoaders();
    }

    @Step("Enter OTP: {otp}")
    public void enterOtp(String otp) {
        type("otp_input", otp);
        waitForLoaders();
    }

    @Step("Skip login")
    public void skipLogin() {
        if (isDisplayed("skip_button")) {
            click("skip_button");
            waitForLoaders();
        }
    }

    @Step("Login with phone number and OTP")
    public void loginWithOtp(String phoneNumber, String otp) {
        enterPhoneNumber(phoneNumber);
        tapContinue();
        enterOtp(otp);
    }

    @Step("Check if login screen is displayed")
    @Override
    public boolean isLoaded() {
        return isDisplayed("phone_input") || isDisplayed("skip_button");
    }
}
