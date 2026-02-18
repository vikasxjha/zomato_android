package com.zomato.automation.models;

import lombok.*;
import java.util.List;

/**
 * Represents an individual item in an order.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderItem {

    private String itemId;
    private String name;
    private int quantity;
    private double price;
    private List<String> customizations;
    private boolean isVeg;
}
