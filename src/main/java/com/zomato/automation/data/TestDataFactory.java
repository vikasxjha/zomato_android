package com.zomato.automation.data;

import com.github.javafaker.Faker;
import com.zomato.automation.models.DeliveryAddress;
import com.zomato.automation.models.OrderItem;
import com.zomato.automation.models.TestUser;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

/**
 * TestDataFactory — generates unique, random test data per thread.
 * Supports:
 * - Random user generation
 * - Random address generation per city
 * - Random food item selection
 * - City switching
 */
public final class TestDataFactory {

    private static final Logger log = LogManager.getLogger(TestDataFactory.class);
    private static final ThreadLocal<Faker> FAKER = ThreadLocal.withInitial(() -> new Faker(new Locale("en-IND")));

    // City-specific coordinates for realistic address generation
    private static final Map<String, double[]> CITY_COORDINATES = Map.of(
            "Mumbai", new double[]{19.0760, 72.8777},
            "Delhi", new double[]{28.7041, 77.1025},
            "Bangalore", new double[]{12.9716, 77.5946},
            "Hyderabad", new double[]{17.3850, 78.4867},
            "Chennai", new double[]{13.0827, 80.2707},
            "Pune", new double[]{18.5204, 73.8567},
            "Kolkata", new double[]{22.5726, 88.3639},
            "Jaipur", new double[]{26.9124, 75.7873}
    );

    private static final List<String> FOOD_ITEMS = List.of(
            "Butter Chicken", "Paneer Tikka", "Biryani", "Masala Dosa",
            "Chicken Momos", "Veg Thali", "Dal Makhani", "Chole Bhature",
            "Pizza Margherita", "Burger Combo", "Pasta Alfredo", "Noodles",
            "Fish Curry", "Chicken Wings", "Spring Rolls", "Garlic Naan"
    );

    private static final List<String> CUSTOMIZATIONS = List.of(
            "Extra Cheese", "No Onion", "Extra Spicy", "Less Oil",
            "Extra Gravy", "Boneless", "Jain", "Gluten Free"
    );

    private static final List<String> COUPON_CODES = List.of(
            "ZOMATO50", "FIRSTORDER", "FLAT100", "FREEDEL",
            "WELCOME20", "TASTY30", "NEWUSER"
    );

    private TestDataFactory() {
    }

    // ─── User Generation ────────────────────────────────────────

    public static TestUser randomUser() {
        Faker faker = FAKER.get();
        String city = randomCity();
        TestUser user = TestUser.builder()
                .name(faker.name().fullName())
                .email(faker.internet().emailAddress())
                .phoneNumber("+91" + faker.number().digits(10))
                .password("Test@" + faker.number().digits(4))
                .city(city)
                .address(randomAddress(city))
                .preferredPayment("UPI")
                .build();
        log.debug("Generated random user: {} in {}", user.getName(), city);
        return user;
    }

    public static TestUser randomUserForCity(String city) {
        Faker faker = FAKER.get();
        return TestUser.builder()
                .name(faker.name().fullName())
                .email(faker.internet().emailAddress())
                .phoneNumber("+91" + faker.number().digits(10))
                .password("Test@" + faker.number().digits(4))
                .city(city)
                .address(randomAddress(city))
                .preferredPayment("UPI")
                .build();
    }

    // ─── Address Generation ─────────────────────────────────────

    public static DeliveryAddress randomAddress(String city) {
        Faker faker = FAKER.get();
        double[] coords = CITY_COORDINATES.getOrDefault(city, CITY_COORDINATES.get("Mumbai"));

        // Add small random offset to coordinates for uniqueness
        double latOffset = ThreadLocalRandom.current().nextDouble(-0.05, 0.05);
        double lonOffset = ThreadLocalRandom.current().nextDouble(-0.05, 0.05);

        return DeliveryAddress.builder()
                .addressLine1(faker.address().streetAddress())
                .addressLine2(faker.address().secondaryAddress())
                .landmark("Near " + faker.company().name())
                .city(city)
                .state(faker.address().state())
                .pincode(faker.address().zipCode().substring(0, 6))
                .latitude(coords[0] + latOffset)
                .longitude(coords[1] + lonOffset)
                .label(randomFrom("Home", "Work", "Other"))
                .build();
    }

    // ─── Food Items ─────────────────────────────────────────────

    public static OrderItem randomFoodItem() {
        Faker faker = FAKER.get();
        return OrderItem.builder()
                .itemId("ITEM-" + faker.number().digits(6))
                .name(randomFrom(FOOD_ITEMS.toArray(new String[0])))
                .quantity(ThreadLocalRandom.current().nextInt(1, 4))
                .price(ThreadLocalRandom.current().nextDouble(99, 599))
                .isVeg(ThreadLocalRandom.current().nextBoolean())
                .customizations(List.of(randomFrom(CUSTOMIZATIONS.toArray(new String[0]))))
                .build();
    }

    public static List<OrderItem> randomFoodItems(int count) {
        return java.util.stream.IntStream.range(0, count)
                .mapToObj(i -> randomFoodItem())
                .toList();
    }

    // ─── Coupon ─────────────────────────────────────────────────

    public static String randomCouponCode() {
        return randomFrom(COUPON_CODES.toArray(new String[0]));
    }

    // ─── City ───────────────────────────────────────────────────

    public static String randomCity() {
        return randomFrom(CITY_COORDINATES.keySet().toArray(new String[0]));
    }

    public static List<String> availableCities() {
        return List.copyOf(CITY_COORDINATES.keySet());
    }

    // ─── Helpers ────────────────────────────────────────────────

    @SafeVarargs
    private static <T> T randomFrom(T... options) {
        return options[ThreadLocalRandom.current().nextInt(options.length)];
    }
}
