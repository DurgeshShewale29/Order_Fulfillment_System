package com.orderfulfillment.controller;

import com.orderfulfillment.dto.AuthRequest;
import com.orderfulfillment.dto.AuthResponse;
import com.orderfulfillment.dto.RegisterRequest;
import com.orderfulfillment.entity.AppUser;
import com.orderfulfillment.entity.Customer;
import com.orderfulfillment.enums.Role;
import com.orderfulfillment.exception.DuplicateResourceException;
import com.orderfulfillment.repository.AppUserRepository;
import com.orderfulfillment.repository.CustomerRepository;
import com.orderfulfillment.util.JwtUtil;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.Locale;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final AppUserRepository userRepository;
    private final CustomerRepository customerRepository;
    private final PasswordEncoder passwordEncoder;

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody AuthRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );
        AppUser user = userRepository.findByUsername(request.getUsername()).orElseThrow();
        String token = jwtUtil.generateToken(user.getUsername(), "ROLE_" + user.getRole().name());
        return ResponseEntity.ok(new AuthResponse(token, user.getUsername(), user.getRole().name()));
    }

    /**
     * Creates a CUSTOMER login together with its customer record. Both rows are written in one
     * transaction so a failure can't leave an orphan customer behind.
     */
    @PostMapping("/register")
    @Transactional
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        String username = request.getUsername();
        String email = request.getEmail().trim().toLowerCase(Locale.ROOT);

        if (userRepository.findByUsername(username).isPresent()) {
            throw new DuplicateResourceException("Username already exists");
        }
        // An existing customer record is never claimed by a self-registration, even with a matching
        // email: that would let anyone who knows the address see that customer's orders.
        if (userRepository.findByEmail(email).isPresent() || customerRepository.findByEmail(email).isPresent()) {
            throw new DuplicateResourceException("Email already in use");
        }

        Customer customer = customerRepository.save(Customer.builder()
                .name(username)
                .email(email)
                .build());

        AppUser user = userRepository.save(AppUser.builder()
                .username(username)
                .email(email)
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .role(Role.CUSTOMER)
                .enabled(true)
                .customer(customer)
                .build());

        String token = jwtUtil.generateToken(user.getUsername(), "ROLE_" + user.getRole().name());
        return ResponseEntity.ok(new AuthResponse(token, user.getUsername(), user.getRole().name()));
    }
}
