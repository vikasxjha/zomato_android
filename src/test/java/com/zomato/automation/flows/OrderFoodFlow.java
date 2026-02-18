package com.zomato.automation.flows;

import com.zomato.automation.models.OrderItem;
import com.zomato.automation.pages.screens.*;
import com.zomato.automation.reporting.StepLogger;
import io.qameta.allure.Step;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.List;

/**
 * Flow: Search restaurant → Add items → Cart → Checkout.
 * The core food ordering business flow.
 */
public class OrderFoodFlow {

    private static final Logger log = LogManager.getLogger(OrderFoodFlow.class);

    private final HomeScreen homeScreen;
    private final SearchScreen searchScreen;
    private final RestaurantMenuScreen menuScreen;
    private final CartScreen cartScreen;
    private final PaymentScreen paymentScreen;

    public OrderFoodFlow() {
        this.homeScreen = new HomeScreen();
        this.searchScreen = new SearchScreen();
        this.menuScreen = new RestaurantMenuScreen();
        this.cartScreen = new CartScreen();
        this.paymentScreen = new PaymentScreen();
    }

    @Step("Search and open restaurant: {restaurantName}")
    public RestaurantMenuScreen searchAndOpenRestaurant(String restaurantName) {
        StepLogger.stepStart("Search restaurant: " + restaurantName);

        homeScreen.tapSearch();
        searchScreen.searchFor(restaurantName);
        searchScreen.tapFirstResult();

        if (menuScreen.isLoaded()) {
            StepLogger.stepSuccess("Restaurant opened: " + menuScreen.getRestaurantName());
        }
        return menuScreen;
    }

    @Step("Add single item from menu")
    public void addSingleItem() {
        StepLogger.stepStart("Add first available item");
        menuScreen.addFirstItem();
        StepLogger.stepSuccess("Item added to cart");
    }

    @Step("Add multiple items by name")
    public void addItems(List<String> itemNames) {
        StepLogger.stepStart("Adding " + itemNames.size() + " items");
        for (String itemName : itemNames) {
            menuScreen.addItemByName(itemName);
            StepLogger.info("Added: {}", itemName);
        }
        StepLogger.stepSuccess("All items added");
    }

    @Step("Navigate to cart")
    public CartScreen goToCart() {
        StepLogger.stepStart("Navigate to cart");
        menuScreen.tapViewCart();

        if (cartScreen.isLoaded()) {
            StepLogger.stepSuccess("Cart screen loaded");
        }
        return cartScreen;
    }

    @Step("Apply coupon: {couponCode}")
    public void applyCoupon(String couponCode) {
        StepLogger.stepStart("Apply coupon: " + couponCode);
        cartScreen.applyCoupon(couponCode);

        if (cartScreen.isCouponApplied()) {
            StepLogger.stepSuccess("Coupon applied: " + couponCode);
        } else {
            StepLogger.stepFail("Apply coupon", "Coupon not applied");
        }
    }

    @Step("Place order from cart")
    public PaymentScreen placeOrder() {
        StepLogger.stepStart("Place order");
        cartScreen.tapPlaceOrder();

        if (paymentScreen.isLoaded()) {
            StepLogger.stepSuccess("Payment screen loaded");
        }
        return paymentScreen;
    }

    @Step("Complete payment via COD")
    public void payWithCOD() {
        StepLogger.stepStart("Pay with Cash on Delivery");
        paymentScreen.selectCOD();
        paymentScreen.tapPayNow();
        StepLogger.stepSuccess("COD payment submitted");
    }

    @Step("Complete payment via UPI: {upiId}")
    public void payWithUPI(String upiId) {
        StepLogger.stepStart("Pay with UPI: " + upiId);
        paymentScreen.selectUPI();
        paymentScreen.enterUpiId(upiId);
        paymentScreen.tapPayNow();
        StepLogger.stepSuccess("UPI payment submitted");
    }

    /**
     * Full end-to-end order flow:
     * Search → Add items → Cart → Coupon → Payment
     */
    @Step("Complete order flow: {restaurantName}")
    public String completeOrderFlow(String restaurantName, List<String> items,
                                     String couponCode, String paymentMethod) {
        StepLogger.stepStart("Complete order flow for: " + restaurantName);

        // Search and open restaurant
        searchAndOpenRestaurant(restaurantName);

        // Add items
        addItems(items);

        // Go to cart
        goToCart();

        // Apply coupon if provided
        if (couponCode != null && !couponCode.isEmpty()) {
            applyCoupon(couponCode);
        }

        // Place order
        placeOrder();

        // Process payment
        switch (paymentMethod.toLowerCase()) {
            case "cod" -> payWithCOD();
            case "upi" -> payWithUPI("test@ybl");
            default -> payWithCOD();
        }

        StepLogger.stepSuccess("Order flow completed");

        // Return order ID from tracking screen
        OrderTrackingScreen trackingScreen = new OrderTrackingScreen();
        return trackingScreen.isLoaded() ? trackingScreen.getOrderId() : "UNKNOWN";
    }

    // ─── Getters for screen access ──────────────────────────────

    public CartScreen getCartScreen() {
        return cartScreen;
    }

    public PaymentScreen getPaymentScreen() {
        return paymentScreen;
    }

    public RestaurantMenuScreen getMenuScreen() {
        return menuScreen;
    }
}
