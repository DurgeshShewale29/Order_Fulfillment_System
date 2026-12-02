package com.orderfulfillment.service;

import com.orderfulfillment.dto.ShipmentDto;
import com.orderfulfillment.entity.OrderItem;
import com.orderfulfillment.entity.Orders;
import com.orderfulfillment.entity.Product;
import com.orderfulfillment.entity.Shipment;
import com.orderfulfillment.enums.OrderStatus;
import com.orderfulfillment.exception.BadRequestException;
import com.orderfulfillment.exception.InvalidOrderStateException;
import com.orderfulfillment.repository.ShipmentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ShipmentServiceTest {

    @Mock
    private ShipmentRepository shipmentRepository;
    @Mock
    private OrderLocker orderLocker;
    @Mock
    private OrderService orderService;
    @Mock
    private InventoryService inventoryService;

    @InjectMocks
    private ShipmentService shipmentService;

    private Orders orderWithTwoItems(OrderStatus status) {
        Orders order = new Orders();
        order.setId(7L);
        order.setStatus(status);
        order.addItem(item(1L, 2));
        order.addItem(item(2L, 3));
        return order;
    }

    private OrderItem item(long productId, int quantity) {
        Product product = new Product();
        product.setId(productId);
        OrderItem item = new OrderItem();
        item.setProduct(product);
        item.setQuantity(quantity);
        return item;
    }

    @Test
    void createShipment_commitsReservedStockForEveryItemAndMarksOrderShipped() {
        when(orderLocker.lock(7L)).thenReturn(Optional.of(orderWithTwoItems(OrderStatus.PACKED)));
        when(shipmentRepository.save(any(Shipment.class))).thenAnswer(i -> i.getArgument(0));

        ShipmentDto dto = shipmentService.createShipment(7L, "UPS", "1Z999");

        verify(inventoryService).commitStock(1L, 1L, 2);
        verify(inventoryService).commitStock(2L, 1L, 3);
        verify(orderService).updateOrderStatus(7L, OrderStatus.SHIPPED);
        assertEquals("UPS", dto.getCarrier());
        assertEquals("IN_TRANSIT", dto.getShipmentStatus());
    }

    @Test
    void createShipment_rejectsOrdersThatAreNotPackedAndTouchesNoStock() {
        when(orderLocker.lock(7L)).thenReturn(Optional.of(orderWithTwoItems(OrderStatus.CONFIRMED)));

        assertThrows(InvalidOrderStateException.class, () -> shipmentService.createShipment(7L, "UPS", "1Z999"));

        verifyNoInteractions(inventoryService, shipmentRepository, orderService);
    }

    @Test
    void updateShipmentStatus_rejectsUnknownStatus() {
        assertThrows(BadRequestException.class, () -> shipmentService.updateShipmentStatus(1L, "FOO"));

        verifyNoInteractions(shipmentRepository, orderService);
    }

    @Test
    void updateShipmentStatus_deliveredMovesOrderToDelivered() {
        Shipment shipment = Shipment.builder()
                .id(1L).order(orderWithTwoItems(OrderStatus.SHIPPED)).shipmentStatus("IN_TRANSIT").build();
        when(shipmentRepository.findById(1L)).thenReturn(Optional.of(shipment));
        when(shipmentRepository.save(any(Shipment.class))).thenAnswer(i -> i.getArgument(0));

        ShipmentDto dto = shipmentService.updateShipmentStatus(1L, "delivered");

        assertEquals("DELIVERED", dto.getShipmentStatus());
        assertNotNull(dto.getDeliveryDate());
        verify(orderService).updateOrderStatus(7L, OrderStatus.DELIVERED);
    }

    @Test
    void updateShipmentStatus_cannotReopenADeliveredShipment() {
        Shipment shipment = Shipment.builder()
                .id(1L).order(orderWithTwoItems(OrderStatus.DELIVERED)).shipmentStatus("DELIVERED").build();
        when(shipmentRepository.findById(1L)).thenReturn(Optional.of(shipment));

        assertThrows(InvalidOrderStateException.class, () -> shipmentService.updateShipmentStatus(1L, "IN_TRANSIT"));

        verifyNoInteractions(orderService);
    }
}
