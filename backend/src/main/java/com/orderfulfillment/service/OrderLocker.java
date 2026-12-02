package com.orderfulfillment.service;

import com.orderfulfillment.entity.Orders;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * Takes a row lock on an order so status transitions and stock changes are serialised.
 *
 * <p>Callers must not load the same order earlier in the request (open-in-view keeps one
 * persistence context per request, so an already-loaded entity would be returned with stale
 * state instead of the freshly locked row).
 */
@Component
@RequiredArgsConstructor
public class OrderLocker {

    private final EntityManager entityManager;

    @Transactional(propagation = Propagation.MANDATORY)
    public Optional<Orders> lock(Long id) {
        // A JPQL query is used instead of EntityManager.find(..., lockMode): find() also outer-joins
        // the inverse one-to-one shipment, which Hibernate cannot combine with FOR UPDATE.
        return entityManager
                .createQuery("select o from Orders o where o.id = :id", Orders.class)
                .setParameter("id", id)
                .setLockMode(LockModeType.PESSIMISTIC_WRITE)
                .getResultStream()
                .findFirst();
    }
}
