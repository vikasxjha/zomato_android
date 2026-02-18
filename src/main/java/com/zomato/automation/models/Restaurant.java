package com.zomato.automation.models;

import lombok.*;
import java.util.List;

/**
 * Represents a restaurant listing.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Restaurant {

    private String restaurantId;
    private String name;
    private String cuisine;
    private double rating;
    private String deliveryTime;
    private double costForTwo;
    private boolean isOpen;
    private List<String> menuCategories;
}
