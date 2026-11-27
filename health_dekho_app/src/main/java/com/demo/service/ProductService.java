package com.demo.service;

import com.demo.dto.ProductResponse;
import com.demo.entity.Customer;
import com.demo.entity.PolicyStatus;
import com.demo.repository.CustomerPolicyRepository;
import com.demo.repository.InsuranceProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

@Service
public class ProductService {

    private final InsuranceProductRepository productRepository;
    private final CustomerPolicyRepository policyRepository;
    private final CustomerService customerService;

    public ProductService(InsuranceProductRepository productRepository, CustomerPolicyRepository policyRepository,
                          CustomerService customerService) {
        this.productRepository = productRepository;
        this.policyRepository = policyRepository;
        this.customerService = customerService;
    }

    /** Active products the customer has no ACTIVE policy for (the duplicate-registration rule). */
    @Transactional(readOnly = true)
    public List<ProductResponse> availableProducts(String email) {
        Customer customer = customerService.getByEmail(email);
        Set<Long> ownedProductIds = policyRepository.findProductIdsByCustomerAndStatus(customer.getId(), PolicyStatus.ACTIVE);
        return productRepository.findByActiveTrueOrderByIdAsc().stream()
                .filter(product -> !ownedProductIds.contains(product.getId()))
                .map(ProductResponse::from)
                .toList();
    }
}
