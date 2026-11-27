package com.demo.service;

import com.demo.dto.PolicyRegistrationRequest;
import com.demo.dto.PolicyRegistrationResponse;
import com.demo.dto.PolicySummaryResponse;
import com.demo.dto.RegistrationPreviewResponse;
import com.demo.entity.AiRecommendationItem;
import com.demo.entity.Customer;
import com.demo.entity.CustomerPolicy;
import com.demo.entity.InsuranceProduct;
import com.demo.entity.PaymentStatus;
import com.demo.entity.PolicyStatus;
import com.demo.entity.PremiumInstallment;
import com.demo.exception.BusinessRuleException;
import com.demo.exception.ResourceNotFoundException;
import com.demo.repository.AiRecommendationItemRepository;
import com.demo.repository.CustomerPolicyRepository;
import com.demo.repository.InsuranceProductRepository;
import com.demo.repository.PremiumInstallmentRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class PolicyService {

    private final CustomerService customerService;
    private final InsuranceProductRepository productRepository;
    private final CustomerPolicyRepository policyRepository;
    private final PremiumInstallmentRepository installmentRepository;
    private final AiRecommendationItemRepository recommendationItemRepository;
    private final PolicyNumberGenerator policyNumberGenerator;

    public PolicyService(CustomerService customerService, InsuranceProductRepository productRepository,
                         CustomerPolicyRepository policyRepository, PremiumInstallmentRepository installmentRepository,
                         AiRecommendationItemRepository recommendationItemRepository,
                         PolicyNumberGenerator policyNumberGenerator) {
        this.customerService = customerService;
        this.productRepository = productRepository;
        this.policyRepository = policyRepository;
        this.installmentRepository = installmentRepository;
        this.recommendationItemRepository = recommendationItemRepository;
        this.policyNumberGenerator = policyNumberGenerator;
    }

    @Transactional(readOnly = true)
    public List<PolicySummaryResponse> listPolicies(String email) {
        Customer customer = customerService.getByEmail(email);
        return policyRepository.findByCustomerIdOrderByStartDateDescIdDesc(customer.getId()).stream()
                .map(PolicySummaryResponse::from)
                .toList();
    }

    /** Server-calculated values used to pre-populate the registration form. */
    @Transactional(readOnly = true)
    public RegistrationPreviewResponse preview(String email, Long productId, LocalDate requestedStartDate) {
        Customer customer = customerService.getByEmail(email);
        InsuranceProduct product = findActiveProduct(productId);
        Quote quote = buildQuote(customer, product, requestedStartDate);
        return new RegistrationPreviewResponse(customer.getFullName(), customer.getDateOfBirth(), customer.getEmail(),
                customer.getPhone(), product.getId(), product.getProductCode(), product.getPolicyType(),
                product.getPolicyName(), product.getTermMonths(), quote.startDate(), quote.maturityDate(),
                product.getPremiumFrequency(), product.getPremiumAmount(), product.getSumInsured(),
                quote.installmentCount(), quote.totalPremium());
    }

    @Transactional
    public PolicyRegistrationResponse register(String email, PolicyRegistrationRequest request) {
        Customer customer = customerService.getByEmail(email);
        InsuranceProduct product = findActiveProduct(request.productId());
        Quote quote = buildQuote(customer, product, request.startDate());

        Optional<AiRecommendationItem> recommendationItem = Optional.ofNullable(request.recommendationItemId())
                .map(itemId -> recommendationItemRepository.findOwnedItem(itemId, customer.getId(), product.getId())
                        .orElseThrow(() -> BusinessRuleException.unprocessable(
                                "The selected recommendation does not match this customer and product.")));

        CustomerPolicy policy = new CustomerPolicy();
        policy.setPolicyNumber(policyNumberGenerator.next());
        policy.setCustomer(customer);
        policy.setProduct(product);
        policy.setStartDate(quote.startDate());
        policy.setMaturityDate(quote.maturityDate());
        policy.setPremiumFrequency(product.getPremiumFrequency());
        policy.setPremiumAmount(product.getPremiumAmount());
        policy.setSumInsured(product.getSumInsured());
        policy.setTotalPremiumPayable(quote.totalPremium());
        policy.setStatus(PolicyStatus.ACTIVE);

        try {
            policyRepository.saveAndFlush(policy);
        } catch (DataIntegrityViolationException e) {
            // Concurrent duplicate caught by the partial unique index (customer_id, product_id) WHERE status = 'ACTIVE'.
            throw BusinessRuleException.conflict("You already have an active policy for this product.");
        }

        List<PremiumInstallment> installments = quote.schedule().stream()
                .map(plan -> {
                    PremiumInstallment installment = new PremiumInstallment();
                    installment.setPolicy(policy);
                    installment.setInstallmentNumber(plan.number());
                    installment.setDueDate(plan.dueDate());
                    installment.setGracePeriodEndDate(plan.gracePeriodEndDate());
                    installment.setScheduledAmount(plan.amount());
                    installment.setPaidAmount(BigDecimal.ZERO);
                    installment.setPaymentStatus(PaymentStatus.PENDING);
                    return installment;
                })
                .toList();
        installmentRepository.saveAll(installments);

        recommendationItem.ifPresent(item -> item.setSelectedForRegistration(true));

        return new PolicyRegistrationResponse(policy.getId(), policy.getPolicyNumber(), product.getPolicyName(),
                policy.getStartDate(), policy.getMaturityDate(), installments.size(), policy.getTotalPremiumPayable(),
                "Policy " + policy.getPolicyNumber() + " registered successfully.");
    }

    private InsuranceProduct findActiveProduct(Long productId) {
        return productRepository.findByIdAndActiveTrue(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Insurance product not found or no longer active."));
    }

    /** Runs every deterministic registration check and computes dates, schedule and total premium. */
    private Quote buildQuote(Customer customer, InsuranceProduct product, LocalDate requestedStartDate) {
        LocalDate today = LocalDate.now();
        LocalDate startDate = requestedStartDate != null ? requestedStartDate : today;

        if (customer.getDateOfBirth().isAfter(today)) {
            throw BusinessRuleException.unprocessable("Date of birth cannot be in the future.");
        }
        if (startDate.isBefore(today)) {
            throw BusinessRuleException.unprocessable("Policy start date cannot be in the past.");
        }
        if (product.getPremiumAmount().signum() <= 0 || product.getSumInsured().signum() <= 0
                || product.getTermMonths() <= 0) {
            throw BusinessRuleException.unprocessable("Premium amount, sum insured and policy term must be positive.");
        }

        int age = PolicyCalculator.ageOn(customer.getDateOfBirth(), startDate);
        if (age < product.getMinEntryAge() || age > product.getMaxEntryAge()) {
            throw BusinessRuleException.unprocessable("You are not eligible for this product: age " + age
                    + " is outside the allowed entry age of " + product.getMinEntryAge() + " to "
                    + product.getMaxEntryAge() + ".");
        }
        if (policyRepository.existsByCustomerIdAndProductIdAndStatus(customer.getId(), product.getId(), PolicyStatus.ACTIVE)) {
            throw BusinessRuleException.conflict("You already have an active policy for this product.");
        }

        LocalDate maturityDate = PolicyCalculator.maturityDate(startDate, product.getTermMonths());
        if (!maturityDate.isAfter(startDate)) {
            throw BusinessRuleException.unprocessable("Policy maturity date must be after the start date.");
        }
        List<PolicyCalculator.InstallmentPlan> schedule = PolicyCalculator.schedule(
                startDate, product.getTermMonths(), product.getPremiumFrequency(), product.getPremiumAmount());
        BigDecimal total = PolicyCalculator.totalPremium(product.getPremiumAmount(), schedule.size());
        return new Quote(startDate, maturityDate, schedule, total);
    }

    private record Quote(LocalDate startDate, LocalDate maturityDate,
                         List<PolicyCalculator.InstallmentPlan> schedule, BigDecimal totalPremium) {
        int installmentCount() {
            return schedule.size();
        }
    }
}
