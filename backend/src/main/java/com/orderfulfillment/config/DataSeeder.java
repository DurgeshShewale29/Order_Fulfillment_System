package com.orderfulfillment.config;

import com.orderfulfillment.entity.*;
import com.orderfulfillment.enums.Role;
import com.orderfulfillment.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.util.List;

/** Demo data and well-known demo passwords: only ever active in the dev profile. */
@Configuration
@Profile("dev")
public class DataSeeder {

    @Bean
    public CommandLineRunner initData(
            AppUserRepository userRepository,
            WarehouseRepository warehouseRepository,
            CategoryRepository categoryRepository,
            ProductRepository productRepository,
            InventoryRepository inventoryRepository,
            CustomerRepository customerRepository,
            PasswordEncoder passwordEncoder) {
        
        return args -> {
            if (userRepository.count() == 0) {
                userRepository.save(AppUser.builder()
                        .username("admin")
                        .email("admin@test.com")
                        .passwordHash(passwordEncoder.encode("admin"))
                        .role(Role.ADMIN)
                        .enabled(true)
                        .build());
                        
                Customer demoCustomer = customerRepository.save(Customer.builder()
                        .name("Demo Customer").email("customer@test.com").phone("555-0102").address("789 Oak St").build());

                userRepository.save(AppUser.builder()
                        .username("customer")
                        .email("customer@test.com")
                        .passwordHash(passwordEncoder.encode("customer"))
                        .role(Role.CUSTOMER)
                        .enabled(true)
                        .customer(demoCustomer)
                        .build());
            }

            if (warehouseRepository.count() == 0) {
                Warehouse w1 = warehouseRepository.save(Warehouse.builder().name("Main Warehouse").location("New York").build());
                Warehouse w2 = warehouseRepository.save(Warehouse.builder().name("West Coast Warehouse").location("California").build());

                Category c1 = categoryRepository.save(Category.builder().name("Electronics").description("Gadgets").build());
                Category c2 = categoryRepository.save(Category.builder().name("Furniture").description("Home").build());

                Product p1 = productRepository.save(Product.builder().sku("ELEC-001").name("Laptop").price(new BigDecimal("999.99")).category(c1).active(true).build());
                Product p2 = productRepository.save(Product.builder().sku("FURN-001").name("Office Chair").price(new BigDecimal("199.50")).category(c2).active(true).build());

                inventoryRepository.save(Inventory.builder().product(p1).warehouse(w1).quantityAvailable(50).reservedQuantity(0).build());
                inventoryRepository.save(Inventory.builder().product(p1).warehouse(w2).quantityAvailable(20).reservedQuantity(0).build());
                inventoryRepository.save(Inventory.builder().product(p2).warehouse(w1).quantityAvailable(100).reservedQuantity(0).build());

                customerRepository.save(Customer.builder().name("Alice Smith").email("alice@test.com").phone("555-0100").address("123 Main St").build());
                customerRepository.save(Customer.builder().name("Bob Jones").email("bob@test.com").phone("555-0101").address("456 Elm St").build());
            }
        };
    }
}
