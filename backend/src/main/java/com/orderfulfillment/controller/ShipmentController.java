package com.orderfulfillment.controller;

import com.orderfulfillment.dto.ShipmentDto;
import com.orderfulfillment.exception.ResourceNotFoundException;
import com.orderfulfillment.service.AccessService;
import com.orderfulfillment.service.OrderService;
import com.orderfulfillment.service.ShipmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/shipments")
@RequiredArgsConstructor
public class ShipmentController {

    private final ShipmentService shipmentService;
    private final OrderService orderService;
    private final AccessService accessService;

    @PostMapping("/order/{orderId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<ShipmentDto> createShipment(
            @PathVariable Long orderId,
            @RequestParam String carrier,
            @RequestParam String trackingNumber) {
        return ResponseEntity.ok(shipmentService.createShipment(orderId, carrier, trackingNumber));
    }

    @GetMapping("/order/{orderId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF', 'CUSTOMER')")
    public ResponseEntity<ShipmentDto> getShipmentByOrderId(@PathVariable Long orderId, Authentication auth) {
        Long scoped = accessService.scopedCustomerId(auth);
        if (scoped != null && !scoped.equals(orderService.getOrderById(orderId).getCustomerId())) {
            throw new ResourceNotFoundException("Shipment not found for order ID " + orderId);
        }
        return ResponseEntity.ok(shipmentService.getShipmentByOrderId(orderId));
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<ShipmentDto> updateShipmentStatus(
            @PathVariable Long id,
            @RequestParam String status) {
        return ResponseEntity.ok(shipmentService.updateShipmentStatus(id, status));
    }
}
