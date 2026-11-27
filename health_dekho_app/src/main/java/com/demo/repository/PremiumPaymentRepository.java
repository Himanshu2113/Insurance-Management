package com.demo.repository;

import com.demo.entity.PremiumPayment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PremiumPaymentRepository extends JpaRepository<PremiumPayment, Long> {
}
