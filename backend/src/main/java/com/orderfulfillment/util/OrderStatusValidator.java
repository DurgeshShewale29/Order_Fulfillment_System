package com.orderfulfillment.util;

import com.orderfulfillment.enums.OrderStatus;
import com.orderfulfillment.exception.InvalidOrderStateException;
import org.springframework.stereotype.Component;

@Component
public class OrderStatusValidator {

    public void validateTransition(OrderStatus current, OrderStatus next) {
        if (current == next) return;

        boolean valid = switch (current) {
            case PENDING -> next == OrderStatus.CONFIRMED || next == OrderStatus.CANCELLED;
            case CONFIRMED -> next == OrderStatus.PACKED || next == OrderStatus.CANCELLED;
            case PACKED -> next == OrderStatus.SHIPPED;
            case SHIPPED -> next == OrderStatus.DELIVERED || next == OrderStatus.RETURNED;
            case DELIVERED -> next == OrderStatus.RETURNED;
            case CANCELLED, RETURNED -> false;
        };

        if (!valid) {
            throw new InvalidOrderStateException("Cannot transition from " + current + " to " + next);
        }
    }
}
