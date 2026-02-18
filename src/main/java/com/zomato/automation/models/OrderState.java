package com.zomato.automation.models;

/**
 * Order state machine.
 * Represents the lifecycle of a Zomato order.
 * <p>
 * PLACED → ACCEPTED → PREPARING → PICKED → NEARBY → DELIVERED
 * Any state → CANCELLED (except DELIVERED)
 */
public enum OrderState {

    PLACED("Order placed by customer"),
    ACCEPTED("Order accepted by restaurant"),
    PREPARING("Food is being prepared"),
    PICKED("Rider has picked up the order"),
    NEARBY("Rider is nearby"),
    DELIVERED("Order delivered successfully"),
    CANCELLED("Order has been cancelled");

    private final String description;

    OrderState(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    /**
     * Returns the valid next state in the happy-path flow.
     */
    public OrderState nextState() {
        return switch (this) {
            case PLACED -> ACCEPTED;
            case ACCEPTED -> PREPARING;
            case PREPARING -> PICKED;
            case PICKED -> NEARBY;
            case NEARBY -> DELIVERED;
            case DELIVERED, CANCELLED -> throw new IllegalStateException(
                    "No next state from terminal state: " + this);
        };
    }

    /**
     * Validates whether transitioning to the target state is legal.
     */
    public boolean canTransitionTo(OrderState target) {
        if (target == CANCELLED && this != DELIVERED) {
            return true; // can cancel from any non-terminal state
        }
        try {
            return nextState() == target;
        } catch (IllegalStateException e) {
            return false;
        }
    }

    /**
     * Returns true if this is a terminal state.
     */
    public boolean isTerminal() {
        return this == DELIVERED || this == CANCELLED;
    }
}
