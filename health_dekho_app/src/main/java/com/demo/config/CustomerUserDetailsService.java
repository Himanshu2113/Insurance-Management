package com.demo.config;

import com.demo.entity.Customer;
import com.demo.repository.CustomerRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * Authenticates customers by email against the {@code customers} table. The table stores no credentials: every
 * customer shares one password, supplied through the CUSTOMER_PASSWORD environment variable. It is BCrypt-hashed
 * once at startup, so it is never compared or kept in memory as plain text after that.
 */
@Service
public class CustomerUserDetailsService implements UserDetailsService {

    private final CustomerRepository customerRepository;
    private final String sharedPasswordHash;

    public CustomerUserDetailsService(CustomerRepository customerRepository, PasswordEncoder passwordEncoder,
                                      @Value("${healthdekho.auth.shared-password}") String sharedPassword) {
        if (sharedPassword == null || sharedPassword.isBlank()) {
            throw new IllegalStateException("CUSTOMER_PASSWORD must be set to a non-empty value.");
        }
        this.customerRepository = customerRepository;
        this.sharedPasswordHash = passwordEncoder.encode(sharedPassword);
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        Customer customer = customerRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new UsernameNotFoundException("Customer not found"));
        return User.withUsername(customer.getEmail())
                .password(sharedPasswordHash)
                .roles("CUSTOMER")
                .build();
    }
}
