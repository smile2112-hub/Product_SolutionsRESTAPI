package com.zest.zest.controller;

import com.zest.zest.dto.ProductRecommendationRequest;
import com.zest.zest.dto.ProductRecommendationResponse;
import com.zest.zest.service.ProductRecommendationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/recommendations")
@Tag(name = "Recommendations", description = "AI-powered product recommendations")
public class ProductRecommendationController {

    private final ProductRecommendationService recommendationService;

    public ProductRecommendationController(ProductRecommendationService recommendationService) {
        this.recommendationService = recommendationService;
    }

    @PostMapping
    @Operation(summary = "Recommend products from the catalog",
            security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<ProductRecommendationResponse> recommend(
            @Valid @RequestBody ProductRecommendationRequest request) {
        return ResponseEntity.ok(recommendationService.recommend(request));
    }
}
