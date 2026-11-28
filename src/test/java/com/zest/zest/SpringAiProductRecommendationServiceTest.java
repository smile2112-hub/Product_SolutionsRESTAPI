package com.zest.zest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.List;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.zest.zest.dto.ProductRecommendationRequest;
import com.zest.zest.entity.Product;
import com.zest.zest.repository.ProductRepository;
import com.zest.zest.service.impl.SpringAiProductRecommendationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

@ExtendWith(MockitoExtension.class)
class SpringAiProductRecommendationServiceTest {

    @Mock
    private ChatModel chatModel;

    @Mock
    private ProductRepository productRepository;

    private SpringAiProductRecommendationService recommendationService;

    @BeforeEach
    void setUp() {
        recommendationService = new SpringAiProductRecommendationService(
                chatModel, productRepository, new ObjectMapper());
    }

    @Test
    void returnsOnlyDistinctProductsFromTheCatalogWithinTheRequestedLimit() {
        Product first = product(1L, "Keyboard");
        Product second = product(2L, "Monitor");
        when(productRepository.findAll(any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(first, second)));
        ChatResponse response = new ChatResponse(List.of(
                new Generation(new AssistantMessage("[2, 2, 999, 1]"))));
        when(chatModel.call(any(Prompt.class))).thenReturn(response);

        ProductRecommendationRequest request = new ProductRecommendationRequest();
        request.setPreference("home office");
        request.setLimit(2);

        var result = recommendationService.recommend(request);

        assertEquals(List.of(2L, 1L), result.getRecommendations().stream()
                .map(item -> item.getId())
                .toList());
    }

    @Test
    void returnsNoRecommendationsWhenCatalogIsEmpty() {
        when(productRepository.findAll(any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of()));

        ProductRecommendationRequest request = new ProductRecommendationRequest();
        request.setPreference("home office");

        assertEquals(0, recommendationService.recommend(request)
                .getRecommendations().size());
        verifyNoInteractions(chatModel);
    }

    private Product product(Long id, String name) {
        Product product = new Product();
        product.setId(id);
        product.setProductName(name);
        return product;
    }
}
