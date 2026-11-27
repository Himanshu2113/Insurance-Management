package com.demo.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "ai_recommendation_item",
        uniqueConstraints = @UniqueConstraint(name = "uq_airec_item_request_product", columnNames = {"recommendation_request_id", "product_id"}))
public class AiRecommendationItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "recommendation_item_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "recommendation_request_id", nullable = false)
    private AiRecommendationRequest request;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private InsuranceProduct product;

    @Column(name = "rank_order", nullable = false)
    private Integer rankOrder;

    @Column(name = "recommendation_reason", nullable = false, length = 2000)
    private String recommendationReason;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Suitability suitability;

    @Column(name = "selected_for_registration", nullable = false)
    private boolean selectedForRegistration = false;

    public Long getId() { return id; }
    public AiRecommendationRequest getRequest() { return request; }
    public void setRequest(AiRecommendationRequest request) { this.request = request; }
    public InsuranceProduct getProduct() { return product; }
    public void setProduct(InsuranceProduct product) { this.product = product; }
    public Integer getRankOrder() { return rankOrder; }
    public void setRankOrder(Integer rankOrder) { this.rankOrder = rankOrder; }
    public String getRecommendationReason() { return recommendationReason; }
    public void setRecommendationReason(String recommendationReason) { this.recommendationReason = recommendationReason; }
    public Suitability getSuitability() { return suitability; }
    public void setSuitability(Suitability suitability) { this.suitability = suitability; }
    public boolean isSelectedForRegistration() { return selectedForRegistration; }
    public void setSelectedForRegistration(boolean selectedForRegistration) { this.selectedForRegistration = selectedForRegistration; }
}
