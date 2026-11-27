package com.demo.service;

import com.demo.ai.AiRecommendationClient;
import com.demo.ai.AiRecommendationClient.AiPick;
import com.demo.dto.RecommendationRequest;
import com.demo.dto.RecommendationResponse;
import com.demo.entity.AiRecommendationItem;
import com.demo.entity.AiRecommendationRequest;
import com.demo.entity.Customer;
import com.demo.entity.InsuranceProduct;
import com.demo.entity.PolicyStatus;
import com.demo.entity.PremiumFrequency;
import com.demo.entity.Suitability;
import com.demo.exception.AiServiceException;
import com.demo.repository.AiRecommendationItemRepository;
import com.demo.repository.AiRecommendationRequestRepository;
import com.demo.repository.CustomerPolicyRepository;
import com.demo.repository.InsuranceProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.SimpleTransactionStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RecommendationServiceTest {

    private static final String EMAIL = "rohan.verma@example.com";

    @Mock CustomerService customerService;
    @Mock InsuranceProductRepository productRepository;
    @Mock CustomerPolicyRepository policyRepository;
    @Mock AiRecommendationRequestRepository requestRepository;
    @Mock AiRecommendationItemRepository itemRepository;
    @Mock AiRecommendationClient aiClient;
    @Mock PlatformTransactionManager transactionManager;

    private RecommendationService service;
    private Customer customer;

    @BeforeEach
    void setUp() {
        service = new RecommendationService(customerService, productRepository, policyRepository, requestRepository,
                itemRepository, aiClient, transactionManager, "test-model", "v1", "rec-v1");

        customer = new Customer();
        ReflectionTestUtils.setField(customer, "id", 1003L);
        customer.setEmail(EMAIL);
        customer.setDateOfBirth(LocalDate.now().minusYears(26));

        when(customerService.getByEmail(EMAIL)).thenReturn(customer);
        when(policyRepository.findProductIdsByCustomerAndStatus(1003L, PolicyStatus.ACTIVE)).thenReturn(Set.of(201L));
        when(productRepository.findByActiveTrueOrderByIdAsc())
                .thenReturn(List.of(product(201L, "HD-TERM-001"), product(202L, "HD-HEALTH-001"), product(203L, "HD-SAV-001")));
    }

    @Test
    void onlyDatabaseCandidatesNotAlreadyOwnedAreRecommended() {
        when(transactionManager.getTransaction(any())).thenReturn(new SimpleTransactionStatus());
        // AI tries to recommend an owned product (201), an invented one, a duplicate and a null entry.
        when(aiClient.recommend(any())).thenReturn(java.util.Arrays.asList(
                new AiPick("hd-health-001", "Matches family cover goal", "HIGH"),
                new AiPick("HD-TERM-001", "Owned already", "HIGH"),
                new AiPick("HD-MADE-UP-999", "Hallucinated", "HIGH"),
                new AiPick("HD-HEALTH-001", "Duplicate", "LOW"),
                null,
                new AiPick("HD-SAV-001", "Savings", "not-a-level")));

        RecommendationResponse response = service.recommend(EMAIL,
                new RecommendationRequest(null, "Health cover for self and parents", "1 year", "HEALTH"));

        assertEquals(26, response.calculatedAge());
        assertEquals(2, response.recommendations().size());
        assertEquals("HD-HEALTH-001", response.recommendations().get(0).productCode());
        assertEquals(1, response.recommendations().get(0).rank());
        assertEquals(Suitability.HIGH, response.recommendations().get(0).suitability());
        assertEquals("HD-SAV-001", response.recommendations().get(1).productCode());
        assertEquals(Suitability.MEDIUM, response.recommendations().get(1).suitability());

        ArgumentCaptor<AiRecommendationRequest> requestCaptor = ArgumentCaptor.forClass(AiRecommendationRequest.class);
        verify(requestRepository).save(requestCaptor.capture());
        assertEquals(26, requestCaptor.getValue().getCalculatedAge());
        assertEquals("test-model", requestCaptor.getValue().getModelName());
        assertEquals("rec-v1", requestCaptor.getValue().getPromptVersion());
        verify(itemRepository, org.mockito.Mockito.times(2)).save(any(AiRecommendationItem.class));
    }

    @Test
    void aiFailurePropagatesAndNothingIsPersisted() {
        when(aiClient.recommend(any())).thenThrow(new AiServiceException("boom"));

        assertThrows(AiServiceException.class, () -> service.recommend(EMAIL, new RecommendationRequest(null, null, null, null)));

        verify(requestRepository, never()).save(any());
    }

    @Test
    void responseWithOnlyInvalidProductsYieldsNoRecommendationsAndNoPersistence() {
        when(aiClient.recommend(any())).thenReturn(List.of(new AiPick("HD-MADE-UP-999", "x", "HIGH")));

        RecommendationResponse response = service.recommend(EMAIL, new RecommendationRequest(null, null, null, null));

        assertTrue(response.recommendations().isEmpty());
        verify(requestRepository, never()).save(any());
    }

    private static InsuranceProduct product(Long id, String code) {
        InsuranceProduct p = new InsuranceProduct();
        ReflectionTestUtils.setField(p, "id", id);
        p.setProductCode(code);
        p.setPolicyName(code);
        p.setPolicyType("HEALTH");
        p.setTermMonths(12);
        p.setPremiumFrequency(PremiumFrequency.YEARLY);
        p.setPremiumAmount(new BigDecimal("1000.00"));
        p.setSumInsured(new BigDecimal("100000.00"));
        p.setMinEntryAge(18);
        p.setMaxEntryAge(65);
        p.setActive(true);
        return p;
    }
}
