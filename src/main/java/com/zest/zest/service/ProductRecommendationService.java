package com.zest.zest.service;

import com.zest.zest.dto.ProductRecommendationRequest;
import com.zest.zest.dto.ProductRecommendationResponse;

public interface ProductRecommendationService {

    ProductRecommendationResponse recommend(ProductRecommendationRequest request);
}
