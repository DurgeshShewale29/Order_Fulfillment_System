package com.orderfulfillment.controller;

import com.orderfulfillment.dto.InventoryAdjustmentDto;
import com.orderfulfillment.entity.Inventory;
import com.orderfulfillment.service.InventoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService inventoryService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<List<Inventory>> getInventory(
            @RequestParam(required = false) Long productId,
            @RequestParam(required = false) Long warehouseId) {
        return ResponseEntity.ok(inventoryService.getInventory(productId, warehouseId));
    }

    @GetMapping("/low-stock")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<List<Inventory>> getLowStock(@RequestParam(defaultValue = "10") int threshold) {
        return ResponseEntity.ok(inventoryService.getLowStock(threshold));
    }

    @PutMapping("/{id}/adjust")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<Inventory> adjustInventory(@PathVariable Long id, @Valid @RequestBody InventoryAdjustmentDto adjustment) {
        return ResponseEntity.ok(inventoryService.adjustInventory(id, adjustment));
    }
}
