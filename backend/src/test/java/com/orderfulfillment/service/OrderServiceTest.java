package com.orderfulfillment.service;

import com.orderfulfillment.dto.OrderCreateRequest;
import com.orderfulfillment.dto.OrderItemDto;
import com.orderfulfillment.entity.Customer;
import com.orderfulfillment.entity.Orders;
import com.orderfulfillment.entity.Product;
import com.orderfulfillment.enums.OrderStatus;
import com.orderfulfillment.repository.CustomerRepository;
import com.orderfulfillment.repository.OrdersRepository;
import com.orderfulfillment.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrdersRepository ordersRepository;
    @Mock
    private CustomerRepository customerRepository;
    @Mock
    private ProductRepository productRepository;
    @Mock
    private InventoryService inventoryService;

    @InjectMocks
    private OrderService orderService;

    private Customer mockCustomer;
    private Product mockProduct;

    @BeforeEach
    void setUp() {
        mockCustomer = new Customer();
        mockCustomer.setId(1L);
        mockCustomer.setName("Test Customer");

        mockProduct = new Product();
        mockProduct.setId(1L);
        mockProduct.setName("Widget");
        mockProduct.setPrice(new BigDecimal("10.00"));
        mockProduct.setActive(true);
    }

    @Test
    void createOrder_Success() {
        OrderCreateRequest request = new OrderCreateRequest();
        request.setCustomerId(1L);
        request.setShippingAddress("  1 Test Street  ");
        
        OrderCreateRequest.OrderItemRequest itemReq = new OrderCreateRequest.OrderItemRequest();
        itemReq.setProductId(1L);
        itemReq.setQuantity(2);
        request.setItems(List.of(itemReq));

        when(customerRepository.findById(1L)).thenReturn(Optional.of(mockCustomer));
        when(productRepository.findById(1L)).thenReturn(Optional.of(mockProduct));
        when(ordersRepository.save(any(Orders.class))).thenAnswer(i -> {
            Orders order = i.getArgument(0);
            order.setId(100L);
            return order;
        });

        var response = orderService.createOrder(request);

        assertNotNull(response);
        assertEquals(OrderStatus.PENDING.name(), response.getStatus().toString());
        assertEquals(new BigDecimal("20.00"), response.getTotalAmount());
        // The address is kept (trimmed) rather than silently dropped.
        assertEquals("1 Test Street", response.getShippingAddress());
        
        // Verify inventory reservation was called
        verify(inventoryService, times(1)).reserveStock(eq(1L), anyLong(), eq(2));
        verify(ordersRepository, times(1)).save(any(Orders.class));
    }

    @Test
    void createOrder_rejectsInactiveProductsWithoutReservingStock() {
        mockProduct.setActive(false);

        OrderCreateRequest request = new OrderCreateRequest();
        request.setCustomerId(1L);
        request.setShippingAddress("1 Test Street");
        OrderCreateRequest.OrderItemRequest itemReq = new OrderCreateRequest.OrderItemRequest();
        itemReq.setProductId(1L);
        itemReq.setQuantity(1);
        request.setItems(List.of(itemReq));

        when(customerRepository.findById(1L)).thenReturn(Optional.of(mockCustomer));
        when(productRepository.findById(1L)).thenReturn(Optional.of(mockProduct));

        assertThrows(com.orderfulfillment.exception.BadRequestException.class, () -> orderService.createOrder(request));
        verifyNoInteractions(inventoryService);
        verify(ordersRepository, never()).save(any(Orders.class));
    }
}
