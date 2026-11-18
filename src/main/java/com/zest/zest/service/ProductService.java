package com.zest.zest.service;

import com.zest.zest.dto.ItemResponse;
import com.zest.zest.dto.ProductRequest;
import com.zest.zest.dto.ProductResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ProductService {
    ProductResponse createProduct(ProductRequest request);
    ProductResponse getProductById(Long id);
    Page<ProductResponse> getAllProducts(Pageable pageable);
    ProductResponse updateProduct(Long id, ProductRequest request);
    void deleteProduct(Long id);
    Page<ItemResponse> getProductItems(Long productId, Pageable pageable);
}
