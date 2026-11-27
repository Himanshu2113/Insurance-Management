package com.demo.service;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/** Generates unique, human-readable policy numbers (HDP-2026-0001) from the policy_number_seq DB sequence. */
@Component
public class PolicyNumberGenerator {

    @PersistenceContext
    private EntityManager entityManager;

    public String next() {
        long sequence = ((Number) entityManager
                .createNativeQuery("select nextval('policy_number_seq')")
                .getSingleResult()).longValue();
        return String.format("HDP-%d-%04d", LocalDate.now().getYear(), sequence);
    }
}
