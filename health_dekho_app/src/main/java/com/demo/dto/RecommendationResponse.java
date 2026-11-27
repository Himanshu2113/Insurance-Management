package com.demo.dto;

import java.util.List;

public record RecommendationResponse(Long recommendationRequestId, Integer calculatedAge,
                                     List<RecommendationItemResponse> recommendations, String message) {
}
