package com.back.domain.product.service;

import com.back.domain.product.entity.Product;
import com.back.domain.search.document.SearchProduct;
import com.back.domain.search.repository.SearchProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@DisplayName("[통합] Product - ES 동기화")
class ProductServiceIntegrationTest {

    @Autowired
    private ProductService productService;

    @Autowired
    private SearchProductRepository searchProductRepository;

    private Product product;

    @BeforeEach
    void setup() {
        product = productService.create("원본 이름", "원본 카테고리", "원본 설명", 1000);
    }

    @Test
    @DisplayName("[수정] Product를 수정하면 SearchProduct에도 반영된다")
    void when_update_product_then_update_elasticsearch_doc() {

        // given
        String updateName = "수정 이름";
        String updateCategory = "수정 카테고리";
        String updatedDescription = "수정 설명";
        int updatedPrice = 2000;

        // when
        productService.update(product.getId(), updateName, updateCategory, updatedDescription, updatedPrice);


        // then
        SearchProduct searchProduct = searchProductRepository
                .findById(product.getId().toString())
                .orElseThrow();

        assertThat(searchProduct.getName()).isEqualTo(updateName);
        assertThat(searchProduct.getCategory()).isEqualTo(updateCategory);
        assertThat(searchProduct.getDescription()).isEqualTo(updatedDescription);
    }

    @Test
    @DisplayName("[삭제] Product를 식제하면 SearchProduct에도 반영된다")
    void when_delete_product_then_delete_elasticsearch_doc() {

        // when
        productService.delete(product.getId());

        // then
        Optional<SearchProduct> searchProduct = searchProductRepository.findById(product.getId().toString());
        assertTrue(searchProduct.isEmpty());
    }
}