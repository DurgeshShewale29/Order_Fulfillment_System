package com.orderfulfillment.repository;

import com.orderfulfillment.entity.Orders;
import com.orderfulfillment.enums.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OrdersRepository extends JpaRepository<Orders, Long> {
    Page<Orders> findByCustomerId(Long customerId, Pageable pageable);

    long countByStatus(OrderStatus status);

    Page<Orders> findByStatus(OrderStatus status, Pageable pageable);

    Page<Orders> findByCustomerIdAndStatus(Long customerId, OrderStatus status, Pageable pageable);
}
