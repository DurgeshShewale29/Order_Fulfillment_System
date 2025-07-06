package com.cca.HCL.order.controller;

import com.cca.HCL.order.ResourceNotFoundException;
import com.cca.HCL.order.dto.OrderRequestDTO;
import com.cca.HCL.order.model.Customer;
import com.cca.HCL.order.model.Order;
import com.cca.HCL.order.model.OrderStatus;
import com.cca.HCL.order.model.Product;
import com.cca.HCL.order.repository.CustomerRepository;
import com.cca.HCL.order.repository.ProductRepository;
import com.cca.HCL.order.service.OrderService;
import jakarta.validation.Valid;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
public class OrderController {
    private final OrderService orderService;
    private final ProductRepository productRepo;
    private final CustomerRepository customerRepo;

    public OrderController(OrderService orderService,
                           ProductRepository productRepo,
                           CustomerRepository customerRepo) {
        this.orderService = orderService;
        this.productRepo  = productRepo;
        this.customerRepo = customerRepo;
    }

    @PostMapping
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<Order> placeOrder(
            @Valid @RequestBody OrderRequestDTO req,
            Authentication auth) {

        Product p = productRepo.findByName(req.getProductName())
                .orElseThrow(() -> new ResourceNotFoundException(
                    "Product not found: " + req.getProductName()));

        String username = auth.getName();
        Customer c = customerRepo.findByUser_Username(username)
                .orElseThrow(() -> new ResourceNotFoundException(
                    "Customer record not found for user: " + username));

        Order o = Order.builder()
                .product(p)
                .customer(c)
                .quantity(req.getQuantity())
                .status(OrderStatus.PENDING)
                .build();

        return ResponseEntity.ok(orderService.placeOrder(o));
    }
    @GetMapping("/my")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<List<Order>> getMyOrders(Authentication auth) {
        String username = auth.getName();
        List<Order> orders = orderService.getOrdersByCustomerUsername(username);
        return ResponseEntity.ok(orders);
    }


    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Order>> getAllOrders() {
        List<Order> orders = orderService.getAllOrders();
        return ResponseEntity.ok(orders);
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Order> updateOrderStatus(
            @PathVariable Long id,
            @RequestParam String status) {

        Order updatedOrder = orderService.updateOrderStatus(id, status);
        return ResponseEntity.ok(updatedOrder);
    }


}
