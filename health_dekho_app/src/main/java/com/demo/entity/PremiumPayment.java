package com.demo.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** Immutable payment transaction history. Schema only for now; payment processing (FR-4) is not implemented yet. */
@Entity
@Table(name = "premium_payments")
public class PremiumPayment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "payment_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "installment_id", nullable = false, updatable = false)
    private PremiumInstallment installment;

    @Column(name = "receipt_number", nullable = false, updatable = false, length = 50)
    private String receiptNumber;

    @Column(name = "payment_date", nullable = false, updatable = false)
    private LocalDate paymentDate;

    @Column(name = "premium_paid", nullable = false, updatable = false, precision = 15, scale = 2)
    private BigDecimal premiumPaid;

    @Column(name = "penalty_paid", updatable = false, precision = 15, scale = 2)
    private BigDecimal penaltyPaid = BigDecimal.ZERO;

    @Column(name = "payment_method", updatable = false, length = 30)
    private String paymentMethod;

    @Column(name = "transaction_reference", unique = true, updatable = false, length = 100)
    private String transactionReference;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    public Long getId() { return id; }
    public PremiumInstallment getInstallment() { return installment; }
    public void setInstallment(PremiumInstallment installment) { this.installment = installment; }
    public String getReceiptNumber() { return receiptNumber; }
    public void setReceiptNumber(String receiptNumber) { this.receiptNumber = receiptNumber; }
    public LocalDate getPaymentDate() { return paymentDate; }
    public void setPaymentDate(LocalDate paymentDate) { this.paymentDate = paymentDate; }
    public BigDecimal getPremiumPaid() { return premiumPaid; }
    public void setPremiumPaid(BigDecimal premiumPaid) { this.premiumPaid = premiumPaid; }
    public BigDecimal getPenaltyPaid() { return penaltyPaid; }
    public void setPenaltyPaid(BigDecimal penaltyPaid) { this.penaltyPaid = penaltyPaid; }
    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
    public String getTransactionReference() { return transactionReference; }
    public void setTransactionReference(String transactionReference) { this.transactionReference = transactionReference; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
