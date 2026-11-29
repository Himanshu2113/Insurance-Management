package com.demo.dto;

import java.util.List;

public record RecommendationResponse(Integer calculatedAge,
                                     List<RecommendationItemResponse> recommendations, String message) {
}
