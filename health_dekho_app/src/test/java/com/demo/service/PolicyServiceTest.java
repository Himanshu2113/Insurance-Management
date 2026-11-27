package com.demo.service;

import com.demo.dto.PolicyRegistrationRequest;
import com.demo.dto.PolicyRegistrationResponse;
import com.demo.entity.Customer;
import com.demo.entity.CustomerPolicy;
import com.demo.entity.InsuranceProduct;
import com.demo.entity.PaymentStatus;
import com.demo.entity.PolicyStatus;
import com.demo.entity.PremiumFrequency;
import com.demo.entity.PremiumInstallment;
import com.demo.exception.BusinessRuleException;
import com.demo.exception.ResourceNotFoundException;
import com.demo.repository.AiRecommendationItemRepository;
import com.demo.repository.CustomerPolicyRepository;
import com.demo.repository.InsuranceProductRepository;
import com.demo.repository.PremiumInstallmentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PolicyServiceTest {

    private static final String EMAIL = "aarav.sharma@example.com";

    @Mock CustomerService customerService;
    @Mock InsuranceProductRepository productRepository;
    @Mock CustomerPolicyRepository policyRepository;
    @Mock PremiumInstallmentRepository installmentRepository;
    @Mock AiRecommendationItemRepository recommendationItemRepository;
    @Mock PolicyNumberGenerator policyNumberGenerator;

    private PolicyService service;
    private Customer customer;
    private InsuranceProduct product;

    @BeforeEach
    void setUp() {
        service = new PolicyService(customerService, productRepository, policyRepository, installmentRepository,
                recommendationItemRepository, policyNumberGenerator);

        customer = new Customer();
        ReflectionTestUtils.setField(customer, "id", 1001L);
        customer.setEmail(EMAIL);
        customer.setFullName("Aarav Sharma");
        customer.setDateOfBirth(LocalDate.now().minusYears(36));
        customer.setPhone("9876501001");

        product = new InsuranceProduct();
        ReflectionTestUtils.setField(product, "id", 202L);
        product.setProductCode("HD-HEALTH-001");
        product.setPolicyName("HealthDekho Family Health");
        product.setPolicyType("HEALTH");
        product.setTermMonths(12);
        product.setPremiumFrequency(PremiumFrequency.QUARTERLY);
        product.setPremiumAmount(new BigDecimal("4500.00"));
        product.setSumInsured(new BigDecimal("1000000.00"));
        product.setMinEntryAge(18);
        product.setMaxEntryAge(65);
        product.setActive(true);

        lenient().when(customerService.getByEmail(EMAIL)).thenReturn(customer);
        lenient().when(productRepository.findByIdAndActiveTrue(202L)).thenReturn(Optional.of(product));
    }

    @Test
    void registersPolicyWithScheduleAndCalculatedTotals() {
        when(policyNumberGenerator.next()).thenReturn("HDP-2026-0001");
        when(policyRepository.existsByCustomerIdAndProductIdAndStatus(1001L, 202L, PolicyStatus.ACTIVE)).thenReturn(false);

        PolicyRegistrationResponse response = service.register(EMAIL, new PolicyRegistrationRequest(202L, null, null));

        assertEquals("HDP-2026-0001", response.policyNumber());
        assertEquals(4, response.installmentCount());
        assertEquals(new BigDecimal("18000.00"), response.totalPremiumPayable());
        assertEquals(LocalDate.now(), response.startDate());
        assertEquals(LocalDate.now().plusMonths(12).minusDays(1), response.maturityDate());

        ArgumentCaptor<CustomerPolicy> policyCaptor = ArgumentCaptor.forClass(CustomerPolicy.class);
        verify(policyRepository).saveAndFlush(policyCaptor.capture());
        assertEquals(PolicyStatus.ACTIVE, policyCaptor.getValue().getStatus());
        assertEquals(new BigDecimal("18000.00"), policyCaptor.getValue().getTotalPremiumPayable());

        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<PremiumInstallment>> installmentCaptor = ArgumentCaptor.forClass(List.class);
        verify(installmentRepository).saveAll(installmentCaptor.capture());
        List<PremiumInstallment> installments = installmentCaptor.getValue();
        assertEquals(4, installments.size());
        assertTrue(installments.stream().allMatch(i -> i.getPaymentStatus() == PaymentStatus.PENDING
                && i.getPaidAmount().signum() == 0
                && i.getGracePeriodEndDate().equals(i.getDueDate().plusMonths(1))));
        assertEquals(1, installments.get(0).getInstallmentNumber());
    }

    @Test
    void rejectsCustomerOutsideProductEntryAge() {
        customer.setDateOfBirth(LocalDate.now().minusYears(70));

        BusinessRuleException ex = assertThrows(BusinessRuleException.class,
                () -> service.register(EMAIL, new PolicyRegistrationRequest(202L, null, null)));

        assertEquals(422, ex.getStatus().value());
        verify(policyRepository, never()).saveAndFlush(any());
    }

    @Test
    void rejectsDuplicateActivePolicyWithConflict() {
        when(policyRepository.existsByCustomerIdAndProductIdAndStatus(1001L, 202L, PolicyStatus.ACTIVE)).thenReturn(true);

        BusinessRuleException ex = assertThrows(BusinessRuleException.class,
                () -> service.register(EMAIL, new PolicyRegistrationRequest(202L, null, null)));

        assertEquals(409, ex.getStatus().value());
        verify(policyRepository, never()).saveAndFlush(any());
    }

    @Test
    void concurrentDuplicateCaughtByIndexIsReportedAsConflict() {
        when(policyNumberGenerator.next()).thenReturn("HDP-2026-0002");
        when(policyRepository.saveAndFlush(any())).thenThrow(new DataIntegrityViolationException("uq_customer_policy_active_product"));

        BusinessRuleException ex = assertThrows(BusinessRuleException.class,
                () -> service.register(EMAIL, new PolicyRegistrationRequest(202L, null, null)));

        assertEquals(409, ex.getStatus().value());
        verify(installmentRepository, never()).saveAll(any());
    }

    @Test
    void rejectsStartDateInThePast() {
        assertThrows(BusinessRuleException.class, () -> service.register(EMAIL,
                new PolicyRegistrationRequest(202L, LocalDate.now().minusDays(1), null)));
    }

    @Test
    void rejectsFutureDateOfBirth() {
        customer.setDateOfBirth(LocalDate.now().plusDays(1));

        assertThrows(BusinessRuleException.class,
                () -> service.register(EMAIL, new PolicyRegistrationRequest(202L, null, null)));
    }

    @Test
    void rejectsTermNotDivisibleByFrequency() {
        product.setTermMonths(10);

        BusinessRuleException ex = assertThrows(BusinessRuleException.class,
                () -> service.register(EMAIL, new PolicyRegistrationRequest(202L, null, null)));

        assertEquals(422, ex.getStatus().value());
    }

    @Test
    void unknownOrInactiveProductIsNotFound() {
        when(productRepository.findByIdAndActiveTrue(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> service.register(EMAIL, new PolicyRegistrationRequest(999L, null, null)));
    }

    @Test
    void previewReturnsServerCalculatedValues() {
        var preview = service.preview(EMAIL, 202L, null);

        assertEquals("Aarav Sharma", preview.customerName());
        assertEquals(4, preview.installmentCount());
        assertEquals(new BigDecimal("18000.00"), preview.totalPremiumPayable());
        assertEquals(LocalDate.now(), preview.startDate());
    }
}
