package com.demo.config;

import com.demo.entity.Customer;
import com.demo.repository.CustomerRepository;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class CustomerUserDetailsServiceTest {

    private final PasswordEncoder encoder = new BCryptPasswordEncoder();
    private final CustomerRepository repository = mock(CustomerRepository.class);

    @Test
    void knownCustomerGetsTheSharedPasswordAsABcryptHash() {
        Customer customer = new Customer();
        customer.setEmail("rahul@gmail.com");
        when(repository.findByEmailIgnoreCase("rahul@gmail.com")).thenReturn(Optional.of(customer));

        UserDetails user = new CustomerUserDetailsService(repository, encoder, "shared-secret")
                .loadUserByUsername("rahul@gmail.com");

        assertTrue(encoder.matches("shared-secret", user.getPassword()));
        assertFalse(encoder.matches("wrong", user.getPassword()));
        assertFalse(user.getPassword().contains("shared-secret"));
    }

    @Test
    void unknownEmailIsRejected() {
        when(repository.findByEmailIgnoreCase("nobody@gmail.com")).thenReturn(Optional.empty());

        assertThrows(UsernameNotFoundException.class,
                () -> new CustomerUserDetailsService(repository, encoder, "x").loadUserByUsername("nobody@gmail.com"));
    }

    @Test
    void blankSharedPasswordFailsFast() {
        assertThrows(IllegalStateException.class, () -> new CustomerUserDetailsService(repository, encoder, " "));
    }
}
