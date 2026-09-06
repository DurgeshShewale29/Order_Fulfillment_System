package com.orderfulfillment.controller;

import com.orderfulfillment.dto.DashboardStatsDto;
import com.orderfulfillment.repository.OrdersRepository;
import com.orderfulfillment.repository.ProductRepository;
import com.orderfulfillment.service.InventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final OrdersRepository ordersRepository;
    private final ProductRepository productRepository;
    private final InventoryService inventoryService;

    @GetMapping("/stats")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<DashboardStatsDto> getStats() {
        long totalOrders = ordersRepository.count();
        // Just a simple approximation for pending orders. Real system would use a custom query.
        long pendingOrders = ordersRepository.findAll().stream()
                .filter(o -> o.getStatus().name().equals("PENDING"))
                .count();
        long totalProducts = productRepository.count();
        long lowStockAlerts = inventoryService.getLowStock(10).size();

        return ResponseEntity.ok(DashboardStatsDto.builder()
                .totalOrders(totalOrders)
                .pendingOrders(pendingOrders)
                .totalProducts(totalProducts)
                .lowStockAlerts(lowStockAlerts)
                .build());
    }
}
