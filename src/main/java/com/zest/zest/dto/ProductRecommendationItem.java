package com.zest.zest.dto;

public class ProductRecommendationItem {

    private final Long id;
    private final String productName;

    public ProductRecommendationItem(Long id, String productName) {
        this.id = id;
        this.productName = productName;
    }

    public Long getId() {
        return id;
    }

    public String getProductName() {
        return productName;
    }
}
