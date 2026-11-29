package com.demo.repository;

import com.demo.entity.CustomerPolicy;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Set;

public interface CustomerPolicyRepository extends JpaRepository<CustomerPolicy, Long> {

    @EntityGraph(attributePaths = "product")
    List<CustomerPolicy> findByCustomerIdOrderByStartDateDescIdDesc(Long customerId);

    /** UNIQUE (customer_id, product_id): a customer can hold a product once, whatever the policy status. */
    boolean existsByCustomerIdAndProductId(Long customerId, Long productId);

    @Query("select p.product.id from CustomerPolicy p where p.customer.id = :customerId")
    Set<Long> findProductIdsByCustomer(@Param("customerId") Long customerId);
}
