package com.zest.zest.dto;

import java.util.List;

public class ProductRecommendationResponse {

    private final String preference;
    private final List<ProductRecommendationItem> recommendations;

    public ProductRecommendationResponse(
            String preference,
            List<ProductRecommendationItem> recommendations) {
        this.preference = preference;
        this.recommendations = recommendations;
    }

    public String getPreference() {
        return preference;
    }

    public List<ProductRecommendationItem> getRecommendations() {
        return recommendations;
    }
}
