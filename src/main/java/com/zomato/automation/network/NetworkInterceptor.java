package com.zomato.automation.network;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.zomato.automation.utils.JsonUtil;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.io.InputStream;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Network interceptor / mock module.
 * Provides pre-canned responses for:
 * - Payment success / failure / timeout
 * - Restaurant closed
 * - Rider unavailable
 * <p>
 * Mock responses are loaded from JSON files under src/test/resources/mock_responses/.
 * In a real framework, these would be injected via a proxy (mitmproxy, Charles)
 * or through app-level feature flags.
 */
public final class NetworkInterceptor {

    private static final Logger log = LogManager.getLogger(NetworkInterceptor.class);
    private static final String MOCK_DIR = "mock_responses/";
    private static final Map<String, Object> activeMocks = new ConcurrentHashMap<>();
    private static final ObjectMapper mapper = JsonUtil.getMapper();

    private NetworkInterceptor() {
    }

    // ─── Payment Mocks ──────────────────────────────────────────

    public static Map<String, Object> getPaymentSuccessResponse() {
        return loadMockResponse("payment_success.json");
    }

    public static Map<String, Object> getPaymentFailureResponse() {
        return loadMockResponse("payment_failure.json");
    }

    public static Map<String, Object> getPaymentTimeoutResponse() {
        return loadMockResponse("payment_timeout.json");
    }

    // ─── Restaurant Mocks ───────────────────────────────────────

    public static Map<String, Object> getRestaurantClosedResponse() {
        return loadMockResponse("restaurant_closed.json");
    }

    // ─── Rider Mocks ────────────────────────────────────────────

    public static Map<String, Object> getRiderUnavailableResponse() {
        return loadMockResponse("rider_unavailable.json");
    }

    // ─── Mock Control ───────────────────────────────────────────

    /**
     * Activates a mock for a given endpoint.
     * In practice, this would configure a proxy or toggle a feature flag.
     */
    public static void activateMock(String endpoint, String mockFile) {
        Map<String, Object> mockData = loadMockResponse(mockFile);
        activeMocks.put(endpoint, mockData);
        log.info("Mock activated for endpoint '{}' → {}", endpoint, mockFile);
    }

    /**
     * Deactivates a mock for a given endpoint.
     */
    public static void deactivateMock(String endpoint) {
        activeMocks.remove(endpoint);
        log.info("Mock deactivated for endpoint '{}'", endpoint);
    }

    /**
     * Clears all active mocks.
     */
    public static void clearAllMocks() {
        activeMocks.clear();
        log.info("All mocks cleared");
    }

    /**
     * Returns the active mock for an endpoint, if any.
     */
    public static Map<String, Object> getActiveMock(String endpoint) {
        return activeMocks.containsKey(endpoint)
                ? (Map<String, Object>) activeMocks.get(endpoint)
                : null;
    }

    /**
     * Simulates network conditions by toggling airplane mode via the driver.
     */
    public static void simulateNetworkDisconnect() {
        log.warn("Simulating network disconnect (airplane mode ON)");
        // This would call DriverActions.toggleAirplaneMode() 
        // Kept separate from driver to maintain layered architecture
    }

    public static void restoreNetwork() {
        log.info("Restoring network connectivity (airplane mode OFF)");
    }

    // ─── Internal ───────────────────────────────────────────────

    @SuppressWarnings("unchecked")
    private static Map<String, Object> loadMockResponse(String fileName) {
        String path = MOCK_DIR + fileName;
        try (InputStream is = Thread.currentThread().getContextClassLoader().getResourceAsStream(path)) {
            if (is == null) {
                throw new IllegalArgumentException("Mock file not found: " + path);
            }
            return mapper.readValue(is, Map.class);
        } catch (IOException e) {
            throw new RuntimeException("Failed to load mock response: " + path, e);
        }
    }
}
