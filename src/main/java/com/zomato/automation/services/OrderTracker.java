package com.zomato.automation.services;

import com.zomato.automation.api.OrderApiService;
import com.zomato.automation.models.OrderState;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.awaitility.Awaitility;
import org.awaitility.core.ConditionTimeoutException;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * OrderTracker — polls backend API and validates order state transitions.
 * <p>
 * Ensures the order follows the state machine:
 * PLACED → ACCEPTED → PREPARING → PICKED → NEARBY → DELIVERED
 */
public class OrderTracker {

    private static final Logger log = LogManager.getLogger(OrderTracker.class);

    private final String orderId;
    private final List<OrderState> transitionHistory = new ArrayList<>();
    private OrderState currentState;

    public OrderTracker(String orderId) {
        this.orderId = orderId;
        this.currentState = OrderApiService.getOrderState(orderId);
        this.transitionHistory.add(currentState);
        log.info("OrderTracker initialized for order: {} | Initial state: {}", orderId, currentState);
    }

    /**
     * Polls until the order reaches the expected state (or timeout).
     *
     * @param expectedState   the target state to wait for
     * @param timeoutSeconds  max wait time
     * @return true if expected state reached
     */
    public boolean waitForState(OrderState expectedState, int timeoutSeconds) {
        log.info("Waiting for order {} to reach state: {} (timeout: {}s)",
                orderId, expectedState, timeoutSeconds);

        try {
            Awaitility.await()
                    .alias("Order state: " + expectedState)
                    .atMost(timeoutSeconds, TimeUnit.SECONDS)
                    .pollInterval(Duration.ofSeconds(3))
                    .until(() -> {
                        OrderState polledState = OrderApiService.getOrderState(orderId);
                        if (polledState != currentState) {
                            log.info("Order {} transitioned: {} → {}",
                                    orderId, currentState, polledState);

                            // Validate transition legality
                            if (!currentState.canTransitionTo(polledState)) {
                                log.error("ILLEGAL state transition: {} → {}", currentState, polledState);
                                throw new IllegalStateException(
                                        String.format("Illegal transition: %s → %s", currentState, polledState));
                            }

                            currentState = polledState;
                            transitionHistory.add(polledState);
                        }
                        return currentState == expectedState;
                    });
            return true;
        } catch (ConditionTimeoutException e) {
            log.error("Order {} did not reach state {} within {}s. Current: {}",
                    orderId, expectedState, timeoutSeconds, currentState);
            return false;
        }
    }

    /**
     * Validates the entire happy-path transition from current state to DELIVERED.
     */
    public boolean validateFullDeliveryFlow(int timeoutPerState) {
        OrderState[] happyPath = {
                OrderState.ACCEPTED, OrderState.PREPARING,
                OrderState.PICKED, OrderState.NEARBY, OrderState.DELIVERED
        };

        for (OrderState state : happyPath) {
            if (currentState.ordinal() >= state.ordinal()) {
                continue; // skip states already passed
            }
            if (!waitForState(state, timeoutPerState)) {
                log.error("Full delivery flow validation FAILED at state: {}", state);
                return false;
            }
        }

        log.info("Full delivery flow validated for order: {}. Transitions: {}",
                orderId, transitionHistory);
        return true;
    }

    /**
     * Returns the recorded state transition history.
     */
    public List<OrderState> getTransitionHistory() {
        return List.copyOf(transitionHistory);
    }

    /**
     * Returns the current known state.
     */
    public OrderState getCurrentState() {
        return currentState;
    }

    /**
     * Checks if cancellation is currently available.
     */
    public boolean isCancellable() {
        return !currentState.isTerminal() && currentState != OrderState.NEARBY;
    }
}
