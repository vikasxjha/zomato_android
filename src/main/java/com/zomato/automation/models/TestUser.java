package com.zomato.automation.models;

import lombok.*;

/**
 * Represents a test user for automation.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TestUser {

    private String name;
    private String email;
    private String phoneNumber;
    private String password;
    private DeliveryAddress address;
    private String city;
    private String preferredPayment;
}
