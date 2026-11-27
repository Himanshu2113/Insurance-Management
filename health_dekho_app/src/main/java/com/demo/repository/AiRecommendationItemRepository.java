package com.demo.repository;

import com.demo.entity.AiRecommendationItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface AiRecommendationItemRepository extends JpaRepository<AiRecommendationItem, Long> {

    /** Looks up an item only if it belongs to the given customer and product. */
    @Query("""
            select i from AiRecommendationItem i
            where i.id = :itemId and i.request.customer.id = :customerId and i.product.id = :productId
            """)
    Optional<AiRecommendationItem> findOwnedItem(@Param("itemId") Long itemId,
                                                 @Param("customerId") Long customerId,
                                                 @Param("productId") Long productId);
}
