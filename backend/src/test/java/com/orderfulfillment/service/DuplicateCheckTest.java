package com.orderfulfillment.service;

import com.orderfulfillment.dto.CustomerDto;
import com.orderfulfillment.dto.ProductDto;
import com.orderfulfillment.entity.Customer;
import com.orderfulfillment.entity.Product;
import com.orderfulfillment.exception.DuplicateResourceException;
import com.orderfulfillment.repository.CategoryRepository;
import com.orderfulfillment.repository.CustomerRepository;
import com.orderfulfillment.repository.ProductRepository;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class DuplicateCheckTest {

    private final ProductRepository productRepository = mock(ProductRepository.class);
    private final CategoryRepository categoryRepository = mock(CategoryRepository.class);
    private final CustomerRepository customerRepository = mock(CustomerRepository.class);

    private final ProductService productService = new ProductService(productRepository, categoryRepository);
    private final CustomerService customerService = new CustomerService(customerRepository);

    private ProductDto productDto(String sku) {
        ProductDto dto = new ProductDto();
        dto.setSku(sku);
        dto.setName("Widget");
        dto.setCategoryId(1L);
        return dto;
    }

    private CustomerDto customerDto(String email) {
        CustomerDto dto = new CustomerDto();
        dto.setName("Jane");
        dto.setEmail(email);
        return dto;
    }

    @Test
    void creatingAProductWithATakenSkuIsRejectedBeforeSaving() {
        when(productRepository.existsBySku("ELEC-001")).thenReturn(true);

        DuplicateResourceException ex = assertThrows(DuplicateResourceException.class,
                () -> productService.createProduct(productDto("ELEC-001")));

        org.junit.jupiter.api.Assertions.assertTrue(ex.getMessage().contains("ELEC-001"));
        verify(productRepository, never()).save(any());
    }

    @Test
    void updatingAProductToAnotherProductsSkuIsRejected() {
        when(productRepository.findById(5L)).thenReturn(Optional.of(new Product()));
        when(productRepository.existsBySkuAndIdNot("ELEC-001", 5L)).thenReturn(true);

        assertThrows(DuplicateResourceException.class,
                () -> productService.updateProduct(5L, productDto("ELEC-001")));
        verify(productRepository, never()).save(any());
    }

    @Test
    void creatingACustomerWithATakenEmailIsRejected() {
        when(customerRepository.findByEmail("a@x.com")).thenReturn(Optional.of(Customer.builder().id(1L).build()));

        assertThrows(DuplicateResourceException.class, () -> customerService.createCustomer(customerDto("a@x.com")));
        verify(customerRepository, never()).save(any());
    }

    @Test
    void editingACustomerKeepingTheirOwnEmailIsAllowed() {
        Customer existing = Customer.builder().id(7L).email("a@x.com").build();
        when(customerRepository.findById(7L)).thenReturn(Optional.of(existing));
        when(customerRepository.findByEmail("a@x.com")).thenReturn(Optional.of(existing));
        when(customerRepository.save(any(Customer.class))).thenAnswer(inv -> inv.getArgument(0));

        assertDoesNotThrow(() -> customerService.updateCustomer(7L, customerDto("a@x.com")));
    }

    @Test
    void editingACustomerToSomeoneElsesEmailIsRejected() {
        Customer self = Customer.builder().id(7L).email("me@x.com").build();
        Customer other = Customer.builder().id(8L).email("a@x.com").build();
        when(customerRepository.findById(7L)).thenReturn(Optional.of(self));
        when(customerRepository.findByEmail("a@x.com")).thenReturn(Optional.of(other));

        assertThrows(DuplicateResourceException.class, () -> customerService.updateCustomer(7L, customerDto("a@x.com")));
        verify(customerRepository, never()).save(any());
    }
}
