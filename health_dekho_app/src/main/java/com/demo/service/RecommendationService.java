package com.demo.service;

import com.demo.ai.AiRecommendationClient;
import com.demo.ai.AiRecommendationClient.AiPick;
import com.demo.ai.AiRecommendationClient.RecommendationContext;
import com.demo.dto.ProductResponse;
import com.demo.dto.RecommendationItemResponse;
import com.demo.dto.RecommendationRequest;
import com.demo.dto.RecommendationResponse;
import com.demo.entity.AiRecommendationItem;
import com.demo.entity.AiRecommendationRequest;
import com.demo.entity.Customer;
import com.demo.entity.InsuranceProduct;
import com.demo.entity.PolicyStatus;
import com.demo.entity.Suitability;
import com.demo.repository.AiRecommendationItemRepository;
import com.demo.repository.AiRecommendationRequestRepository;
import com.demo.repository.CustomerPolicyRepository;
import com.demo.repository.InsuranceProductRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Orchestrates FR-2: candidate selection and the final output filter are deterministic; only the ranking and
 * rationale come from the AI model. The AI call runs outside any DB transaction.
 */
@Service
public class RecommendationService {

    private static final int MAX_RECOMMENDATIONS = 5;

    private final CustomerService customerService;
    private final InsuranceProductRepository productRepository;
    private final CustomerPolicyRepository policyRepository;
    private final AiRecommendationRequestRepository requestRepository;
    private final AiRecommendationItemRepository itemRepository;
    private final AiRecommendationClient aiClient;
    private final TransactionTemplate transactionTemplate;
    private final String modelName;
    private final String modelVersion;
    private final String promptVersion;

    public RecommendationService(CustomerService customerService, InsuranceProductRepository productRepository,
                                 CustomerPolicyRepository policyRepository,
                                 AiRecommendationRequestRepository requestRepository,
                                 AiRecommendationItemRepository itemRepository, AiRecommendationClient aiClient,
                                 PlatformTransactionManager transactionManager,
                                 @Value("${spring.ai.bedrock.converse.chat.options.model}") String modelName,
                                 @Value("${healthdekho.ai.model-version}") String modelVersion,
                                 @Value("${healthdekho.ai.prompt-version}") String promptVersion) {
        this.customerService = customerService;
        this.productRepository = productRepository;
        this.policyRepository = policyRepository;
        this.requestRepository = requestRepository;
        this.itemRepository = itemRepository;
        this.aiClient = aiClient;
        this.transactionTemplate = new TransactionTemplate(transactionManager);
        this.modelName = modelName;
        this.modelVersion = modelVersion;
        this.promptVersion = promptVersion;
    }

    public RecommendationResponse recommend(String email, RecommendationRequest request) {
        Customer customer = customerService.getByEmail(email);
        LocalDate dateOfBirth = request.dateOfBirth() != null ? request.dateOfBirth() : customer.getDateOfBirth();
        int age = PolicyCalculator.ageOn(dateOfBirth, LocalDate.now());

        // Candidates: active products minus those the customer already holds an ACTIVE policy for.
        Set<Long> ownedProductIds = policyRepository.findProductIdsByCustomerAndStatus(customer.getId(), PolicyStatus.ACTIVE);
        List<InsuranceProduct> candidates = productRepository.findByActiveTrueOrderByIdAsc().stream()
                .filter(product -> !ownedProductIds.contains(product.getId()))
                .toList();
        if (candidates.isEmpty()) {
            return new RecommendationResponse(null, age, List.of(),
                    "There are no available products left to recommend.");
        }

        List<ProductResponse> candidateDtos = candidates.stream().map(ProductResponse::from).toList();
        List<AiPick> picks = aiClient.recommend(new RecommendationContext(age, request.insuranceGoals(),
                request.preferredTerm(), request.insuranceType(), candidateDtos));

        // Keep only picks that reference a real candidate product, de-duplicated, in the AI's ranking order.
        Map<String, InsuranceProduct> byCode = candidates.stream()
                .collect(Collectors.toMap(p -> p.getProductCode().toUpperCase(Locale.ROOT), Function.identity()));
        Set<String> seen = new HashSet<>();
        List<AiPick> validPicks = picks.stream()
                .filter(pick -> pick != null && pick.productCode() != null
                        && byCode.containsKey(pick.productCode().trim().toUpperCase(Locale.ROOT))
                        && seen.add(pick.productCode().trim().toUpperCase(Locale.ROOT)))
                .limit(MAX_RECOMMENDATIONS)
                .toList();

        if (validPicks.isEmpty()) {
            return new RecommendationResponse(null, age, List.of(),
                    "No suitable products could be recommended for the details provided.");
        }

        return transactionTemplate.execute(status -> {
            AiRecommendationRequest saved = new AiRecommendationRequest();
            saved.setCustomer(customer);
            saved.setInsuranceGoals(blankToNull(request.insuranceGoals()));
            saved.setPreferredTerm(blankToNull(request.preferredTerm()));
            saved.setPreferredPolicyType(blankToNull(request.insuranceType()));
            saved.setCalculatedAge(age);
            saved.setModelName(modelName);
            saved.setModelVersion(modelVersion);
            saved.setPromptVersion(promptVersion);
            requestRepository.save(saved);

            List<RecommendationItemResponse> items = new ArrayList<>();
            int rank = 1;
            for (AiPick pick : validPicks) {
                InsuranceProduct product = byCode.get(pick.productCode().trim().toUpperCase(Locale.ROOT));
                AiRecommendationItem item = new AiRecommendationItem();
                item.setRequest(saved);
                item.setProduct(product);
                item.setRankOrder(rank);
                item.setRecommendationReason(truncate(pick.reason() == null ? "" : pick.reason().trim(), 2000));
                item.setSuitability(parseSuitability(pick.suitability()));
                itemRepository.save(item);
                items.add(new RecommendationItemResponse(item.getId(), rank, product.getId(), product.getProductCode(),
                        product.getPolicyName(), product.getPolicyType(), product.getTermMonths(),
                        product.getSumInsured(), product.getPremiumFrequency(), product.getPremiumAmount(),
                        item.getRecommendationReason(), item.getSuitability()));
                rank++;
            }
            return new RecommendationResponse(saved.getId(), age, items, null);
        });
    }

    private static Suitability parseSuitability(String value) {
        if (value != null) {
            try {
                return Suitability.valueOf(value.trim().toUpperCase(Locale.ROOT));
            } catch (IllegalArgumentException ignored) {
                // fall through to the default below
            }
        }
        return Suitability.MEDIUM;
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private static String truncate(String value, int max) {
        return value.length() <= max ? value : value.substring(0, max);
    }
}
