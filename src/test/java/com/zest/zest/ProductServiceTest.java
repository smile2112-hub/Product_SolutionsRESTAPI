package com.zest.zest;

import com.zest.zest.dto.ItemResponse;
import com.zest.zest.dto.ProductRequest;
import com.zest.zest.dto.ProductResponse;
import com.zest.zest.exception.ProductNotFoundException;
import com.zest.zest.service.ProductService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class ProductServiceTest {

    @Autowired
    private ProductService productService;

    @Test
    void shouldCreateProduct() {
        ProductRequest request = new ProductRequest();
        request.setProductName("Laptop");
        request.setCreatedBy("admin");

        ProductResponse saved = productService.createProduct(request);

        assertNotNull(saved);
        assertNotNull(saved.getId());
        assertEquals("Laptop", saved.getProductName());
        assertEquals("admin", saved.getCreatedBy());
    }

    @Test
    void shouldGetProductById() {
        ProductRequest request = new ProductRequest();
        request.setProductName("Phone");
        request.setCreatedBy("admin");

        ProductResponse created = productService.createProduct(request);
        ProductResponse found = productService.getProductById(created.getId());

        assertEquals(created.getId(), found.getId());
        assertEquals("Phone", found.getProductName());
    }

    @Test
    void shouldThrowWhenProductNotFound() {
        assertThrows(ProductNotFoundException.class, () -> productService.getProductById(999L));
    }

    @Test
    void shouldUpdateProduct() {
        ProductRequest createRequest = new ProductRequest();
        createRequest.setProductName("Tablet");
        createRequest.setCreatedBy("admin");

        ProductResponse created = productService.createProduct(createRequest);

        ProductRequest updateRequest = new ProductRequest();
        updateRequest.setProductName("Updated Tablet");
        updateRequest.setCreatedBy("admin");
        updateRequest.setModifiedBy("manager");

        ProductResponse updated = productService.updateProduct(created.getId(), updateRequest);

        assertEquals("Updated Tablet", updated.getProductName());
        assertEquals("manager", updated.getModifiedBy());
    }

    @Test
    void shouldDeleteProduct() {
        ProductRequest request = new ProductRequest();
        request.setProductName("Keyboard");
        request.setCreatedBy("admin");

        ProductResponse created = productService.createProduct(request);
        productService.deleteProduct(created.getId());

        assertThrows(ProductNotFoundException.class, () -> productService.getProductById(created.getId()));
    }

    @Test
    void shouldGetProductItems() {
        ProductRequest request = new ProductRequest();
        request.setProductName("Monitor");
        request.setCreatedBy("admin");

        ProductResponse created = productService.createProduct(request);
        Page<ItemResponse> items = productService.getProductItems(created.getId(), PageRequest.of(0, 10));

        assertNotNull(items);
        assertEquals(0, items.getTotalElements());
        assertNotNull(items.getContent());
    }
}
