package com.demo.dto;

import com.demo.entity.Customer;

import java.time.LocalDate;

public record CustomerResponse(Long customerId, String fullName, String email, LocalDate dateOfBirth, String phone, String address) {

    public static CustomerResponse from(Customer c) {
        return new CustomerResponse(c.getId(), c.getFullName(), c.getEmail(), c.getDateOfBirth(), c.getPhone(), c.getAddress());
    }
}
