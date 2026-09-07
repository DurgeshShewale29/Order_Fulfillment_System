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
    void commitStock_Success() {
        when(inventoryRepository.findByProductIdAndWarehouseIdForUpdate(1L, 1L))
            .thenReturn(Optional.of(mockInventory));

        inventoryService.commitStock(1L, 1L, 5);

        assertEquals(45, mockInventory.getQuantityAvailable());
        assertEquals(5, mockInventory.getReservedQuantity());
        verify(inventoryRepository, times(1)).save(mockInventory);
    }
}
