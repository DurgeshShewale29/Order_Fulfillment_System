package com.orderfulfillment.service;

import com.orderfulfillment.entity.AppUser;
import com.orderfulfillment.repository.AppUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AccessService {

    private final AppUserRepository userRepository;

    /**
     * Returns the customer id the caller is restricted to, or {@code null} if the caller is
     * ADMIN/STAFF and unrestricted. A CUSTOMER-only caller must have a linked customer record.
     */
    public Long scopedCustomerId(Authentication auth) {
        boolean unrestricted = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN") || a.getAuthority().equals("ROLE_STAFF"));
        if (unrestricted) {
            return null;
        }
        AppUser user = userRepository.findByUsername(auth.getName())
                .orElseThrow(() -> new AccessDeniedException("Unknown user"));
        if (user.getCustomer() == null) {
            throw new AccessDeniedException("No customer account is linked to this user");
        }
        return user.getCustomer().getId();
    }
}
