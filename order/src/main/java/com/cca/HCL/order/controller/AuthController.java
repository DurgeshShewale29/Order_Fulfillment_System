package com.cca.HCL.order.controller;

import com.cca.HCL.order.dto.RegisterRequest;
import com.cca.HCL.order.model.Admin;
import com.cca.HCL.order.model.Customer;
import com.cca.HCL.order.model.Role;
import com.cca.HCL.order.model.User;
import com.cca.HCL.order.repository.AdminRepository;
import com.cca.HCL.order.repository.CustomerRepository;
import com.cca.HCL.order.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AdminRepository adminRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @PostMapping("/register")
    public String registerFirstUser(@RequestBody RegisterRequest request) {
        if (request.getRole().equalsIgnoreCase("ADMIN")) {
            boolean adminExists = adminRepository.count() > 0;
            if (adminExists) {
                return "Admin already exists. Use /auth/register/admin with Basic Auth.";
            }
        }
        return registerByRole(request);
    }

    @PostMapping("/register/admin")
    @PreAuthorize("hasRole('ADMIN')")
    public String registerAdminByAdmin(@RequestBody RegisterRequest request) {
        if (!request.getRole().equalsIgnoreCase("ADMIN")) {
            return "Invalid role. Only ADMIN role allowed here.";
        }
        return registerByRole(request);
    }

    private String registerByRole(RegisterRequest request) {
        if (userRepository.findByUsername(request.getUsername()).isPresent()) {
            return "Username already exists!";
        }

        Role role = Role.valueOf(request.getRole().toUpperCase());

        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(role);
        userRepository.save(user);

        if (role == Role.ADMIN) {
            Admin admin = new Admin();
            admin.setAdminName(request.getAdminName());
            admin.setAdminMail(request.getAdminMail());
            admin.setAdminNumber(request.getAdminNumber());
            admin.setAdminAddress(request.getAdminAddress());
            admin.setUser(user);
            adminRepository.save(admin);
        } else if (role == Role.CUSTOMER) {
            Customer customer = new Customer();
            customer.setCustomerName(request.getCustomerName());
            customer.setCustomerMail(request.getCustomerMail());
            customer.setCustomerNumber(request.getCustomerNumber());
            customer.setCustomerAddress(request.getCustomerAddress());
            customer.setUser(user);
            customerRepository.save(customer);
        }

        return "User registered successfully!";
    }
}
