package com.zomato.automation.models;

import lombok.*;

/**
 * Represents a delivery address.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeliveryAddress {

    private String addressLine1;
    private String addressLine2;
    private String landmark;
    private String city;
    private String state;
    private String pincode;
    private double latitude;
    private double longitude;
    private String label; // Home, Work, Other
}
