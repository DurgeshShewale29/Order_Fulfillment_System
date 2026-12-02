package com.orderfulfillment.controller;

import com.orderfulfillment.dto.OrderCreateRequest;
import com.orderfulfillment.dto.OrderDto;
import com.orderfulfillment.enums.OrderStatus;
import com.orderfulfillment.exception.InvalidOrderStateException;
import com.orderfulfillment.exception.ResourceNotFoundException;
import com.orderfulfillment.service.AccessService;
import com.orderfulfillment.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final AccessService accessService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF', 'CUSTOMER')")
    public ResponseEntity<OrderDto> createOrder(@Valid @RequestBody OrderCreateRequest request, Authentication auth) {
        Long scoped = accessService.scopedCustomerId(auth);
        if (scoped != null) {
            // Customers can only place orders for their own customer record.
            request.setCustomerId(scoped);
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(orderService.createOrder(request));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF', 'CUSTOMER')")
    public ResponseEntity<Page<OrderDto>> getOrders(
            @RequestParam(required = false) Long customerId,
            @RequestParam(required = false) OrderStatus status,
            @PageableDefault(size = 20, sort = "id", direction = Sort.Direction.DESC) Pageable pageable,
            Authentication auth) {
        Long scoped = accessService.scopedCustomerId(auth);
        Long effectiveCustomerId = scoped != null ? scoped : customerId;
        return ResponseEntity.ok(orderService.getOrders(effectiveCustomerId, status, pageable));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF', 'CUSTOMER')")
    public ResponseEntity<OrderDto> getOrderById(@PathVariable Long id, Authentication auth) {
        OrderDto order = orderService.getOrderById(id);
        assertCanAccess(order, auth);
        return ResponseEntity.ok(order);
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<OrderDto> updateOrderStatus(
            @PathVariable Long id,
            @RequestParam OrderStatus status) {
        // SHIPPED and DELIVERED must go through the shipment endpoints so the shipment record
        // exists and stock is committed. Allowing them here would skip both.
        if (status == OrderStatus.SHIPPED || status == OrderStatus.DELIVERED) {
            throw new InvalidOrderStateException(
                    "Use the shipment endpoints to move an order to " + status);
        }
        return ResponseEntity.ok(orderService.updateOrderStatus(id, status));
    }

    @PostMapping("/{id}/cancel")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF', 'CUSTOMER')")
    public ResponseEntity<Void> cancelOrder(
            @PathVariable Long id,
            @RequestParam(required = false) String reason,
            Authentication auth) {
        // Ownership is verified inside the service, on the locked order row.
        orderService.cancelOrder(id, reason, accessService.scopedCustomerId(auth));
        return ResponseEntity.noContent().build();
    }

    /** Customers get 404 (not 403) for other customers' orders so order IDs can't be probed. */
    private void assertCanAccess(OrderDto order, Authentication auth) {
        Long scoped = accessService.scopedCustomerId(auth);
        if (scoped != null && !scoped.equals(order.getCustomerId())) {
            throw new ResourceNotFoundException("Order not found");
        }
    }
}
