package com.demo.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Table and seed data only. Claim submission/assessment (FE-1) is intentionally not implemented; no repository,
 * service or controller uses this entity yet.
 */
@Entity
@Table(name = "insurance_claims")
public class InsuranceClaim {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "claim_id")
    private Long id;

    @Column(name = "claim_number", nullable = false, unique = true, length = 50)
    private String claimNumber;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "policy_id", nullable = false)
    private CustomerPolicy policy;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @Column(name = "claim_date", nullable = false)
    private LocalDate claimDate;

    @Column(name = "claim_amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal claimAmount;

    @Column(name = "claim_description", nullable = false, columnDefinition = "TEXT")
    private String claimDescription;

    @Column(name = "documents_attached")
    private Boolean documentsAttached = false;

    @Column(name = "document_status", length = 30)
    private String documentStatus = "PENDING";

    @Column(name = "premium_compliance_status", length = 30)
    private String premiumComplianceStatus = "PENDING";

    @Column(name = "ai_assessment_summary", columnDefinition = "TEXT")
    private String aiAssessmentSummary;

    @Column(name = "claim_status", length = 30)
    private String claimStatus = "SUBMITTED";

    @Column(name = "decision_reason", columnDefinition = "TEXT")
    private String decisionReason;

    @Column(name = "approver_id", length = 100)
    private String approverId;

    @Column(name = "decision_timestamp")
    private LocalDateTime decisionTimestamp;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    public Long getId() { return id; }
    public String getClaimNumber() { return claimNumber; }
    public CustomerPolicy getPolicy() { return policy; }
    public Customer getCustomer() { return customer; }
    public LocalDate getClaimDate() { return claimDate; }
    public BigDecimal getClaimAmount() { return claimAmount; }
    public String getClaimDescription() { return claimDescription; }
    public Boolean getDocumentsAttached() { return documentsAttached; }
    public String getDocumentStatus() { return documentStatus; }
    public String getPremiumComplianceStatus() { return premiumComplianceStatus; }
    public String getAiAssessmentSummary() { return aiAssessmentSummary; }
    public String getClaimStatus() { return claimStatus; }
    public String getDecisionReason() { return decisionReason; }
    public String getApproverId() { return approverId; }
    public LocalDateTime getDecisionTimestamp() { return decisionTimestamp; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
