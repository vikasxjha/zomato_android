package com.zomato.automation.models;

import lombok.*;
import java.util.List;

/**
 * Represents a Zomato order with all relevant attributes.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Order {

    private String orderId;
    private String restaurantId;
    private String restaurantName;
    private List<OrderItem> items;
    private double subtotal;
    private double deliveryFee;
    private double taxes;
    private double discount;
    private double totalAmount;
    private String couponCode;
    private OrderState status;
    private String paymentMethod;
    private String paymentStatus;
    private DeliveryAddress deliveryAddress;
    private String estimatedDeliveryTime;
    private String riderId;
    private String riderName;
}
