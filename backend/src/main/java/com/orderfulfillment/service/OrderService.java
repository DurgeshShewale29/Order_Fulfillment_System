package com.orderfulfillment.service;

import com.orderfulfillment.dto.OrderCreateRequest;
import com.orderfulfillment.dto.OrderDto;
import com.orderfulfillment.dto.OrderItemDto;
import com.orderfulfillment.entity.Customer;
import com.orderfulfillment.entity.OrderItem;
import com.orderfulfillment.entity.Orders;
import com.orderfulfillment.entity.Product;
import com.orderfulfillment.enums.OrderStatus;
import com.orderfulfillment.exception.BadRequestException;
import com.orderfulfillment.exception.ResourceNotFoundException;
import com.orderfulfillment.repository.CustomerRepository;
import com.orderfulfillment.repository.OrdersRepository;
import com.orderfulfillment.repository.ProductRepository;
import com.orderfulfillment.util.OrderStatusValidator;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrdersRepository ordersRepository;
    private final CustomerRepository customerRepository;
    private final ProductRepository productRepository;
    private final InventoryService inventoryService;
    private final OrderStatusValidator statusValidator;
    private final OrderLocker orderLocker;

    @Transactional
    public OrderDto createOrder(OrderCreateRequest request) {
        Customer customer = customerRepository.findById(request.getCustomerId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));

        Orders order = new Orders();
        order.setCustomer(customer);
        order.setStatus(OrderStatus.PENDING);
        order.setShippingAddress(request.getShippingAddress().trim());
        order.setOrderNumber("ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());

        BigDecimal total = BigDecimal.ZERO;

        for (OrderCreateRequest.OrderItemRequest itemReq : request.getItems()) {
            Product product = productRepository.findById(itemReq.getProductId())
                    .orElseThrow(() -> new ResourceNotFoundException("Product not found"));
            if (!product.isActive()) {
                throw new BadRequestException("Product " + product.getName() + " is no longer available");
            }

            // Assume warehouseId 1 for now (Main Warehouse)
            inventoryService.reserveStock(product.getId(), 1L, itemReq.getQuantity());

            OrderItem orderItem = new OrderItem();
            orderItem.setProduct(product);
            orderItem.setQuantity(itemReq.getQuantity());
            orderItem.setPriceAtOrderTime(product.getPrice());
            
            order.addItem(orderItem);

            total = total.add(product.getPrice().multiply(new BigDecimal(itemReq.getQuantity())));
        }

        order.setTotalAmount(total);
        return mapToDto(ordersRepository.save(order));
    }

    public Page<OrderDto> getOrders(Long customerId, OrderStatus status, Pageable pageable) {
        Page<Orders> orders;
        if (customerId != null && status != null) {
            orders = ordersRepository.findByCustomerIdAndStatus(customerId, status, pageable);
        } else if (customerId != null) {
            orders = ordersRepository.findByCustomerId(customerId, pageable);
        } else if (status != null) {
            orders = ordersRepository.findByStatus(status, pageable);
        } else {
            orders = ordersRepository.findAll(pageable);
        }
        return orders.map(this::mapToDto);
    }

    public OrderDto getOrderById(Long id) {
        return mapToDto(ordersRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Order not found")));
    }

    @Transactional
    public OrderDto updateOrderStatus(Long id, OrderStatus newStatus) {
        return updateOrderStatus(id, newStatus, null, null);
    }

    private OrderDto updateOrderStatus(Long id, OrderStatus newStatus, String reason, Long restrictToCustomerId) {
        // Row lock: a concurrent cancel/ship of the same order waits here and then sees the new
        // status, so stock is released or committed exactly once.
        Orders order = orderLocker.lock(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));

        // Ownership is checked on the locked row. Customers get "not found" for other people's orders.
        if (restrictToCustomerId != null && !restrictToCustomerId.equals(order.getCustomer().getId())) {
            throw new ResourceNotFoundException("Order not found");
        }

        statusValidator.validateTransition(order.getStatus(), newStatus);

        // Handle cancellations
        if (newStatus == OrderStatus.CANCELLED && (order.getStatus() == OrderStatus.PENDING || order.getStatus() == OrderStatus.CONFIRMED)) {
            for (OrderItem item : order.getItems()) {
                inventoryService.releaseStock(item.getProduct().getId(), 1L, item.getQuantity());
            }
            if (reason != null && !reason.isBlank()) {
                order.setCancellationReason(reason.length() > 255 ? reason.substring(0, 255) : reason);
            }
        }

        order.setStatus(newStatus);
        return mapToDto(ordersRepository.save(order));
    }

    /**
     * @param restrictToCustomerId when non-null, the order must belong to this customer
     *                             (used for CUSTOMER callers); null for staff.
     */
    @Transactional
    public void cancelOrder(Long id, String reason, Long restrictToCustomerId) {
        updateOrderStatus(id, OrderStatus.CANCELLED, reason, restrictToCustomerId);
    }

    private OrderDto mapToDto(Orders order) {
        OrderDto dto = new OrderDto();
        dto.setId(order.getId());
        dto.setOrderNumber(order.getOrderNumber());
        dto.setCustomerId(order.getCustomer().getId());
        dto.setCustomerName(order.getCustomer().getName());
        dto.setStatus(order.getStatus());
        dto.setTotalAmount(order.getTotalAmount());
        dto.setCreatedAt(order.getCreatedAt());
        dto.setCancellationReason(order.getCancellationReason());
        dto.setShippingAddress(order.getShippingAddress());
        
        if (order.getItems() != null) {
            dto.setItems(order.getItems().stream().map(item -> {
                OrderItemDto itemDto = new OrderItemDto();
                itemDto.setId(item.getId());
                itemDto.setProductId(item.getProduct().getId());
                itemDto.setProductName(item.getProduct().getName());
                itemDto.setQuantity(item.getQuantity());
                itemDto.setPriceAtOrderTime(item.getPriceAtOrderTime());
                return itemDto;
            }).collect(Collectors.toList()));
        }
        return dto;
    }
}
