package com.orderfulfillment.service;

import com.orderfulfillment.dto.ShipmentDto;
import com.orderfulfillment.entity.Orders;
import com.orderfulfillment.entity.Shipment;
import com.orderfulfillment.enums.OrderStatus;
import com.orderfulfillment.exception.ResourceNotFoundException;
import com.orderfulfillment.repository.OrdersRepository;
import com.orderfulfillment.repository.ShipmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class ShipmentService {

    private final ShipmentRepository shipmentRepository;
    private final OrdersRepository ordersRepository;
    private final OrderService orderService;

    @Transactional
    public ShipmentDto createShipment(Long orderId, String carrier, String trackingNumber) {
        Orders order = ordersRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));
                
        // Ensure order is PACKED or CONFIRMED before shipping
        if (order.getStatus() != OrderStatus.PACKED && order.getStatus() != OrderStatus.CONFIRMED) {
            throw new IllegalStateException("Order must be PACKED before shipping.");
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
        Shipment shipment = shipmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Shipment not found"));
                
        shipment.setShipmentStatus(status);
        
        if ("DELIVERED".equalsIgnoreCase(status)) {
            shipment.setDeliveryDate(LocalDateTime.now());
            orderService.updateOrderStatus(shipment.getOrder().getId(), OrderStatus.DELIVERED);
        }
        
        return mapToDto(shipmentRepository.save(shipment));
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
