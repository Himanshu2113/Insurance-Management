package com.demo.service;

import com.demo.dto.CustomerResponse;
import com.demo.dto.RegisterRequest;
import com.demo.entity.Customer;
import com.demo.entity.CustomerStatus;
import com.demo.exception.BusinessRuleException;
import com.demo.exception.ResourceNotFoundException;
import com.demo.repository.CustomerRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final PasswordEncoder passwordEncoder;

    public CustomerService(CustomerRepository customerRepository, PasswordEncoder passwordEncoder) {
        this.customerRepository = customerRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public CustomerResponse register(RegisterRequest request) {
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        if (customerRepository.existsByEmailIgnoreCase(email)) {
            throw BusinessRuleException.conflict("An account with this email already exists.");
        }
        Customer customer = new Customer();
        customer.setEmail(email);
        customer.setPasswordHash(passwordEncoder.encode(request.password()));
        customer.setFullName(request.fullName().trim());
        customer.setDateOfBirth(request.dateOfBirth());
        customer.setPhone(request.phone().trim());
        customer.setStatus(CustomerStatus.ACTIVE);
        try {
            return CustomerResponse.from(customerRepository.saveAndFlush(customer));
        } catch (DataIntegrityViolationException e) {
            throw BusinessRuleException.conflict("An account with this email already exists.");
        }
    }

    @Transactional(readOnly = true)
    public Customer getByEmail(String email) {
        return customerRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found."));
    }

    @Transactional(readOnly = true)
    public CustomerResponse getProfile(String email) {
        return CustomerResponse.from(getByEmail(email));
    }
}
