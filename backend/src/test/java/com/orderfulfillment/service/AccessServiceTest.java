package com.orderfulfillment.service;

import com.orderfulfillment.entity.AppUser;
import com.orderfulfillment.entity.Customer;
import com.orderfulfillment.repository.AppUserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccessServiceTest {

    @Mock
    private AppUserRepository userRepository;

    @InjectMocks
    private AccessService accessService;

    private Authentication auth(String username, String role) {
        return new UsernamePasswordAuthenticationToken(
                username, null, List.of(new SimpleGrantedAuthority(role)));
    }

    @Test
    void adminIsUnrestricted() {
        assertNull(accessService.scopedCustomerId(auth("admin", "ROLE_ADMIN")));
        verifyNoInteractions(userRepository);
    }

    @Test
    void staffIsUnrestricted() {
        assertNull(accessService.scopedCustomerId(auth("staff", "ROLE_STAFF")));
        verifyNoInteractions(userRepository);
    }

    @Test
    void customerIsScopedToTheLinkedCustomerRecord() {
        Customer customer = new Customer();
        customer.setId(42L);
        AppUser user = AppUser.builder().username("jane").customer(customer).build();
        when(userRepository.findByUsername("jane")).thenReturn(Optional.of(user));

        assertEquals(42L, accessService.scopedCustomerId(auth("jane", "ROLE_CUSTOMER")));
    }

    @Test
    void customerWithoutLinkedRecordIsDenied() {
        AppUser user = AppUser.builder().username("jane").build();
        when(userRepository.findByUsername("jane")).thenReturn(Optional.of(user));

        assertThrows(AccessDeniedException.class,
                () -> accessService.scopedCustomerId(auth("jane", "ROLE_CUSTOMER")));
    }

    @Test
    void unknownUserIsDenied() {
        when(userRepository.findByUsername("ghost")).thenReturn(Optional.empty());

        assertThrows(AccessDeniedException.class,
                () -> accessService.scopedCustomerId(auth("ghost", "ROLE_CUSTOMER")));
    }
}
