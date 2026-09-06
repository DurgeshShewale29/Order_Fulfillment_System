package com.orderfulfillment.service;

import com.orderfulfillment.dto.InventoryAdjustmentDto;
import com.orderfulfillment.entity.Inventory;
import com.orderfulfillment.exception.InsufficientStockException;
import com.orderfulfillment.exception.ResourceNotFoundException;
import com.orderfulfillment.repository.InventoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class InventoryService {

    private final InventoryRepository inventoryRepository;

    public List<Inventory> getInventory(Long productId, Long warehouseId) {
        if (productId != null && warehouseId != null) {
            return inventoryRepository.findByProductIdAndWarehouseId(productId, warehouseId);
        }
        return inventoryRepository.findAll();
    }

    public List<Inventory> getLowStock(int threshold) {
        return inventoryRepository.findLowStock(threshold);
    }

    @Transactional
    public Inventory adjustInventory(Long id, InventoryAdjustmentDto adjustment) {
        Inventory inventory = inventoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Inventory record not found"));
        
        int newQuantity = inventory.getQuantityAvailable() + adjustment.getDelta();
        if (newQuantity < 0) {
            throw new InsufficientStockException("Cannot adjust inventory below 0");
        }
        
        inventory.setQuantityAvailable(newQuantity);
        return inventoryRepository.save(inventory);
    }

    @Transactional
    public void reserveStock(Long productId, Long warehouseId, int quantity) {
        Inventory inventory = inventoryRepository.findByProductIdAndWarehouseIdForUpdate(productId, warehouseId)
                .orElseThrow(() -> new ResourceNotFoundException("Inventory not found for product/warehouse combination"));
                
        if (inventory.getQuantityAvailable() - inventory.getReservedQuantity() < quantity) {
            throw new InsufficientStockException("Insufficient stock for product ID: " + productId);
        }
        
        inventory.setReservedQuantity(inventory.getReservedQuantity() + quantity);
        inventoryRepository.save(inventory);
    }

    @Transactional
    public void releaseStock(Long productId, Long warehouseId, int quantity) {
        Inventory inventory = inventoryRepository.findByProductIdAndWarehouseIdForUpdate(productId, warehouseId)
                .orElseThrow(() -> new ResourceNotFoundException("Inventory not found for product/warehouse combination"));
                
        int newReserved = inventory.getReservedQuantity() - quantity;
        inventory.setReservedQuantity(Math.max(newReserved, 0));
        inventoryRepository.save(inventory);
    }

    @Transactional
    public void commitStock(Long productId, Long warehouseId, int quantity) {
        Inventory inventory = inventoryRepository.findByProductIdAndWarehouseIdForUpdate(productId, warehouseId)
                .orElseThrow(() -> new ResourceNotFoundException("Inventory not found for product/warehouse combination"));
                
        inventory.setQuantityAvailable(inventory.getQuantityAvailable() - quantity);
        inventory.setReservedQuantity(inventory.getReservedQuantity() - quantity);
        inventoryRepository.save(inventory);
    }
}
