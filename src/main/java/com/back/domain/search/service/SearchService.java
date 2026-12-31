package com.back.domain.search.service;

import com.back.domain.product.repository.ProductRepository;
import com.back.domain.search.document.SearchProduct;
import com.back.domain.search.repository.SearchProductRepository;
import com.back.domain.search.service.request.SearchProductCondition;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.IndexOperations;
import org.springframework.stereotype.Service;

import java.text.Normalizer;
import java.util.List;

import static java.text.Normalizer.Form.NFD;

@Slf4j
@Service
@RequiredArgsConstructor
public class SearchService {

    private final ProductRepository productRepository;
    private final SearchProductRepository searchProductRepository;
    private final ElasticsearchOperations elasticsearchOperations;

    // 재색인
    public void syncAll() {
        IndexOperations indexOps = elasticsearchOperations.indexOps(SearchProduct.class);
        indexOps.delete();
        indexOps.createWithMapping();

        List<SearchProduct> products = productRepository.findAll()
                .stream()
                .map(SearchProduct::from)
                .toList();
        searchProductRepository.saveAll(products);

        log.debug("검색용 상품 {}건 저장", products.size());
    }

    public SearchProduct save(SearchProduct searchProduct) {
        return searchProductRepository.save(searchProduct);
    }

    public void delete(String id) {
        searchProductRepository.deleteById(id);
    }

    public Page<SearchProduct> search(SearchProductCondition condition, Pageable pageable) {
        if (condition.isAllCategory()) {
            return searchAll(condition.keyword(), pageable);
        }

        return searchProductRepository.findByNameAndCategory(
                condition.keyword(), condition.category(), pageable);
    }

    private Page<SearchProduct> searchAll(String keyword, Pageable pageable) {
        Page<SearchProduct> products = searchProductRepository.findByName(keyword, pageable);

        if (products.getTotalElements() > 0) {
            return products;
        }

        Page<SearchProduct> fuzzyProducts = searchProductRepository.findByNameFuzzy(keyword, pageable);

        if (fuzzyProducts.getTotalElements() > 0)
            return fuzzyProducts;

        return searchProductRepository.findByNormalizedNameFuzzy(Normalizer.normalize(keyword, NFD), pageable);
    }

    public List<String> autoComplete(@NotBlank String keyword) {
        return searchProductRepository.findByAutoName(keyword, PageRequest.of(0, 5))
                .stream()
                .map(SearchProduct::getName)
                .toList();
    }
}
