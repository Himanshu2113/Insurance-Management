package com.demo.repository;

import com.demo.entity.CustomerPolicy;
import com.demo.entity.PolicyStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Set;

public interface CustomerPolicyRepository extends JpaRepository<CustomerPolicy, Long> {

    @EntityGraph(attributePaths = "product")
    List<CustomerPolicy> findByCustomerIdOrderByStartDateDescIdDesc(Long customerId);

    boolean existsByCustomerIdAndProductIdAndStatus(Long customerId, Long productId, PolicyStatus status);

    @Query("select p.product.id from CustomerPolicy p where p.customer.id = :customerId and p.status = :status")
    Set<Long> findProductIdsByCustomerAndStatus(@Param("customerId") Long customerId, @Param("status") PolicyStatus status);
}
