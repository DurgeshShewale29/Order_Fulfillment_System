package com.orderfulfillment.service;

import com.orderfulfillment.entity.Inventory;
import com.orderfulfillment.repository.InventoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InventoryServiceTest {

    @Mock
    private InventoryRepository inventoryRepository;

    @InjectMocks
    private InventoryService inventoryService;

    private Inventory mockInventory;

    @BeforeEach
    void setUp() {
        mockInventory = new Inventory();
        mockInventory.setId(1L);
        mockInventory.setQuantityAvailable(50);
        mockInventory.setReservedQuantity(10);
    }

    @Test
    void reserveStock_Success() {
        when(inventoryRepository.findByProductIdAndWarehouseIdForUpdate(1L, 1L))
            .thenReturn(Optional.of(mockInventory));

        inventoryService.reserveStock(1L, 1L, 20);

        assertEquals(50, mockInventory.getQuantityAvailable());
        assertEquals(30, mockInventory.getReservedQuantity());
        verify(inventoryRepository, times(1)).save(mockInventory);
    }

    @Test
    void reserveStock_InsufficientStock() {
        when(inventoryRepository.findByProductIdAndWarehouseIdForUpdate(1L, 1L))
            .thenReturn(Optional.of(mockInventory));

        RuntimeException exception = assertThrows(RuntimeException.class, () -> 
            inventoryService.reserveStock(1L, 1L, 50)
        );

        assertEquals("Insufficient stock for product ID: 1", exception.getMessage());
        assertEquals(10, mockInventory.getReservedQuantity()); // Should remain unchanged
        verify(inventoryRepository, never()).save(any());
    }

    @Test
    void releaseStock_Success() {
        when(inventoryRepository.findByProductIdAndWarehouseIdForUpdate(1L, 1L))
            .thenReturn(Optional.of(mockInventory));

        inventoryService.releaseStock(1L, 1L, 5);

        assertEquals(50, mockInventory.getQuantityAvailable());
        assertEquals(5, mockInventory.getReservedQuantity());
        verify(inventoryRepository, times(1)).save(mockInventory);
    }

    @Test
    void adjustInventory_addsStock() {
        when(inventoryRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(mockInventory));
        when(inventoryRepository.save(mockInventory)).thenReturn(mockInventory);

        var adjustment = new com.orderfulfillment.dto.InventoryAdjustmentDto();
        adjustment.setDelta(5);
        inventoryService.adjustInventory(1L, adjustment);

        assertEquals(55, mockInventory.getQuantityAvailable());
    }

    @Test
    void adjustInventory_canRemoveStockDownToTheReservedQuantity() {
        when(inventoryRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(mockInventory));
        when(inventoryRepository.save(mockInventory)).thenReturn(mockInventory);

        var adjustment = new com.orderfulfillment.dto.InventoryAdjustmentDto();
        adjustment.setDelta(-40); // 50 -> 10, exactly the 10 reserved
        inventoryService.adjustInventory(1L, adjustment);

        assertEquals(10, mockInventory.getQuantityAvailable());
    }

    @Test
    void adjustInventory_rejectsGoingBelowReservedStock() {
        when(inventoryRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(mockInventory));

        var adjustment = new com.orderfulfillment.dto.InventoryAdjustmentDto();
        adjustment.setDelta(-41); // would leave 9, below the 10 reserved for open orders

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> inventoryService.adjustInventory(1L, adjustment));

        assertTrue(ex.getMessage().contains("10 units reserved"));
        assertEquals(50, mockInventory.getQuantityAvailable());
        verify(inventoryRepository, never()).save(any());
    }

    @Test
    void commitStock_Success() {
        when(inventoryRepository.findByProductIdAndWarehouseIdForUpdate(1L, 1L))
            .thenReturn(Optional.of(mockInventory));

        inventoryService.commitStock(1L, 1L, 5);

        assertEquals(45, mockInventory.getQuantityAvailable());
        assertEquals(5, mockInventory.getReservedQuantity());
        verify(inventoryRepository, times(1)).save(mockInventory);
    }
}
