package com.cca.HCL.order.service;

import com.cca.HCL.order.ResourceNotFoundException;
import com.cca.HCL.order.model.Order;
import com.cca.HCL.order.model.OrderStatus;
import com.cca.HCL.order.repository.OrderRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OrderService {
    private final OrderRepository orderRepository;

    public OrderService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    public Order placeOrder(Order order) {
        return orderRepository.save(order);
    }

    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    public Order getOrderById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with ID: " + id));
    }

    public Order updateOrderStatus(Long id, String statusStr) {
        Order order = getOrderById(id);
        try {
        	order.setStatus(OrderStatus.valueOf(statusStr.toUpperCase()));
        } catch (IllegalArgumentException ex) {
            throw new ResourceNotFoundException("Invalid status: " + statusStr);
        }
        return orderRepository.save(order);
    }

    public void deleteOrder(Long id) {
        Order order = getOrderById(id);
        orderRepository.delete(order);
    }
    public List<Order> getOrdersByCustomerUsername(String username) {
        return orderRepository.findByCustomer_User_Username(username);
    }

}
