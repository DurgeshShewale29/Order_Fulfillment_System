package com.orderfulfillment.service;

import com.orderfulfillment.dto.ShipmentDto;
import com.orderfulfillment.entity.OrderItem;
import com.orderfulfillment.entity.Orders;
import com.orderfulfillment.entity.Shipment;
import com.orderfulfillment.enums.OrderStatus;
import com.orderfulfillment.exception.BadRequestException;
import com.orderfulfillment.exception.InvalidOrderStateException;
import com.orderfulfillment.exception.ResourceNotFoundException;
import com.orderfulfillment.repository.ShipmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class ShipmentService {

    private static final String DELIVERED = "DELIVERED";
    private static final Set<String> ALLOWED_STATUSES = Set.of("IN_TRANSIT", DELIVERED);

    private final ShipmentRepository shipmentRepository;
    private final OrderLocker orderLocker;
    private final OrderService orderService;
    private final InventoryService inventoryService;

    @Transactional
    public ShipmentDto createShipment(Long orderId, String carrier, String trackingNumber) {
        requireText(carrier, "Carrier");
        requireText(trackingNumber, "Tracking number");
        carrier = carrier.trim();
        trackingNumber = trackingNumber.trim();

        // Locked so two concurrent "ship" requests can't both commit the same stock.
        Orders order = orderLocker.lock(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));
                
        if (order.getStatus() != OrderStatus.PACKED) {
            throw new InvalidOrderStateException("Order must be PACKED before shipping");
        }

        // Move reserved stock out of inventory: reserved -> shipped (quantityAvailable and reservedQuantity both drop).
        // Warehouse 1 matches the reservation made in OrderService.createOrder.
        for (OrderItem item : order.getItems()) {
            inventoryService.commitStock(item.getProduct().getId(), 1L, item.getQuantity());
        }

        Shipment shipment = Shipment.builder()
                .order(order)
                .carrier(carrier)
                .trackingNumber(trackingNumber)
                .shippedDate(LocalDateTime.now())
                .shipmentStatus("IN_TRANSIT")
                .build();
                
        shipment = shipmentRepository.save(shipment);
        
        // Update order status
        orderService.updateOrderStatus(orderId, OrderStatus.SHIPPED);
        
        return mapToDto(shipment);
    }

    public ShipmentDto getShipmentByOrderId(Long orderId) {
        Shipment shipment = shipmentRepository.findByOrderId(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Shipment not found for order ID " + orderId));
        return mapToDto(shipment);
    }

    @Transactional
    public ShipmentDto updateShipmentStatus(Long id, String status) {
        String normalized = status == null ? "" : status.trim().toUpperCase();
        if (!ALLOWED_STATUSES.contains(normalized)) {
            throw new BadRequestException("Shipment status must be one of " + ALLOWED_STATUSES);
        }

        Shipment shipment = shipmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Shipment not found"));

        if (DELIVERED.equals(shipment.getShipmentStatus())) {
            throw new InvalidOrderStateException("Shipment is already delivered");
        }

        shipment.setShipmentStatus(normalized);
        
        if (DELIVERED.equals(normalized)) {
            shipment.setDeliveryDate(LocalDateTime.now());
            orderService.updateOrderStatus(shipment.getOrder().getId(), OrderStatus.DELIVERED);
        }
        
        return mapToDto(shipmentRepository.save(shipment));
    }

    private static void requireText(String value, String label) {
        if (value == null || value.isBlank()) {
            throw new BadRequestException(label + " is required");
        }
        if (value.trim().length() > 255) {
            throw new BadRequestException(label + " must be at most 255 characters");
        }
    }

    private ShipmentDto mapToDto(Shipment shipment) {
        ShipmentDto dto = new ShipmentDto();
        dto.setId(shipment.getId());
        dto.setOrderId(shipment.getOrder().getId());
        dto.setCarrier(shipment.getCarrier());
        dto.setTrackingNumber(shipment.getTrackingNumber());
        dto.setShippedDate(shipment.getShippedDate());
        dto.setDeliveryDate(shipment.getDeliveryDate());
        dto.setShipmentStatus(shipment.getShipmentStatus());
        return dto;
    }
}
