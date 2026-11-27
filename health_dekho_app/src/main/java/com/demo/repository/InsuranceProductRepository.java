package com.demo.repository;

import com.demo.entity.InsuranceProduct;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface InsuranceProductRepository extends JpaRepository<InsuranceProduct, Long> {
    List<InsuranceProduct> findByActiveTrueOrderByIdAsc();

    Optional<InsuranceProduct> findByIdAndActiveTrue(Long id);
}
