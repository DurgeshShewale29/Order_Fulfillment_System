package com.orderfulfillment.util;

import com.orderfulfillment.enums.OrderStatus;
import com.orderfulfillment.exception.InvalidOrderStateException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class OrderStatusValidatorTest {

    private final OrderStatusValidator validator = new OrderStatusValidator();

    @Test
    void testValidTransitions() {
        assertDoesNotThrow(() -> validator.validateTransition(OrderStatus.PENDING, OrderStatus.CONFIRMED));
        assertDoesNotThrow(() -> validator.validateTransition(OrderStatus.PENDING, OrderStatus.CANCELLED));
        assertDoesNotThrow(() -> validator.validateTransition(OrderStatus.CONFIRMED, OrderStatus.PACKED));
        assertDoesNotThrow(() -> validator.validateTransition(OrderStatus.PACKED, OrderStatus.SHIPPED));
        assertDoesNotThrow(() -> validator.validateTransition(OrderStatus.SHIPPED, OrderStatus.DELIVERED));
    }

    @Test
    void testInvalidTransitions() {
        // Pending cannot skip to shipped
        assertThrows(InvalidOrderStateException.class, () -> 
            validator.validateTransition(OrderStatus.PENDING, OrderStatus.SHIPPED)
        );

        // Cancelled is terminal
        assertThrows(InvalidOrderStateException.class, () -> 
            validator.validateTransition(OrderStatus.CANCELLED, OrderStatus.CONFIRMED)
        );

        // Delivered can only be returned, not packed
        assertThrows(InvalidOrderStateException.class, () -> 
            validator.validateTransition(OrderStatus.DELIVERED, OrderStatus.PACKED)
        );
    }
}
