package com.zomato.automation.api;

import com.zomato.automation.models.Order;
import com.zomato.automation.models.OrderState;
import io.restassured.response.Response;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Map;

/**
 * Order-specific API operations.
 * Used to validate backend state after UI actions.
 */
public final class OrderApiService {

    private static final Logger log = LogManager.getLogger(OrderApiService.class);
    private static final String ORDERS_ENDPOINT = "/orders";

    private OrderApiService() {
    }

    /**
     * Fetches order details by orderId.
     */
    public static Response getOrderById(String orderId) {
        log.info("Fetching order details for: {}", orderId);
        return ApiClient.get(ORDERS_ENDPOINT + "/" + orderId);
    }

    /**
     * Verifies order status matches expected state.
     */
    public static boolean verifyOrderStatus(String orderId, OrderState expectedState) {
        Response response = getOrderById(orderId);
        String actualStatus = response.jsonPath().getString("status");
        log.info("Order {} — expected: {}, actual: {}", orderId, expectedState, actualStatus);
        return expectedState.name().equalsIgnoreCase(actualStatus);
    }

    /**
     * Fetches the current order state enum.
     */
    public static OrderState getOrderState(String orderId) {
        Response response = getOrderById(orderId);
        String status = response.jsonPath().getString("status");
        return OrderState.valueOf(status.toUpperCase());
    }

    /**
     * Validates the pricing breakdown of an order.
     */
    public static Response getOrderPricing(String orderId) {
        return ApiClient.get(ORDERS_ENDPOINT + "/" + orderId + "/pricing");
    }

    /**
     * Cancels an order via API.
     */
    public static Response cancelOrder(String orderId, String reason) {
        Map<String, String> body = Map.of(
                "orderId", orderId,
                "cancellationReason", reason
        );
        return ApiClient.post(ORDERS_ENDPOINT + "/" + orderId + "/cancel", body);
    }

    /**
     * Fetches ETA for an order.
     */
    public static Response getOrderEta(String orderId) {
        return ApiClient.get(ORDERS_ENDPOINT + "/" + orderId + "/eta");
    }

    /**
     * Validates coupon application via API.
     */
    public static Response validateCoupon(String couponCode, String restaurantId) {
        Map<String, String> body = Map.of(
                "code", couponCode,
                "restaurantId", restaurantId
        );
        return ApiClient.post("/coupons/validate", body);
    }
}
