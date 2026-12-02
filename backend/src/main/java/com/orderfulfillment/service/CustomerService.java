package com.orderfulfillment.service;

import com.orderfulfillment.dto.CustomerDto;
import com.orderfulfillment.entity.Customer;
import com.orderfulfillment.exception.DuplicateResourceException;
import com.orderfulfillment.exception.ResourceNotFoundException;
import com.orderfulfillment.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerRepository customerRepository;

    public List<CustomerDto> getAllCustomers() {
        return customerRepository.findAll().stream().map(this::mapToDto).collect(Collectors.toList());
    }

    public CustomerDto getCustomerById(Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));
        return mapToDto(customer);
    }

    public CustomerDto createCustomer(CustomerDto dto) {
        dto.setEmail(normalizeEmail(dto.getEmail()));
        customerRepository.findByEmail(dto.getEmail()).ifPresent(existing -> {
            throw new DuplicateResourceException("A customer with email " + dto.getEmail() + " already exists");
        });
        Customer customer = Customer.builder()
                .name(dto.getName())
                .email(dto.getEmail())
                .phone(dto.getPhone())
                .address(dto.getAddress())
                .build();
        return mapToDto(customerRepository.save(customer));
    }

    public CustomerDto updateCustomer(Long id, CustomerDto dto) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));
        dto.setEmail(normalizeEmail(dto.getEmail()));
        customerRepository.findByEmail(dto.getEmail())
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new DuplicateResourceException("A customer with email " + dto.getEmail() + " already exists");
                });
        customer.setName(dto.getName());
        customer.setEmail(dto.getEmail());
        customer.setPhone(dto.getPhone());
        customer.setAddress(dto.getAddress());
        return mapToDto(customerRepository.save(customer));
    }

    public void deleteCustomer(Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));
        customerRepository.delete(customer);
    }

    /** Emails are stored trimmed and lower-case so "A@x.com" and "a@x.com" are the same customer. */
    private String normalizeEmail(String email) {
        return email == null ? null : email.trim().toLowerCase();
    }

    private CustomerDto mapToDto(Customer customer) {
        CustomerDto dto = new CustomerDto();
        dto.setId(customer.getId());
        dto.setName(customer.getName());
        dto.setEmail(customer.getEmail());
        dto.setPhone(customer.getPhone());
        dto.setAddress(customer.getAddress());
        dto.setCreatedAt(customer.getCreatedAt());
        return dto;
    }
}
