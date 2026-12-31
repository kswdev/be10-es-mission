package com.back.domain.search.repository;

import com.back.domain.search.document.SearchProduct;
import jakarta.validation.constraints.NotBlank;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.elasticsearch.annotations.Query;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;

public interface SearchProductRepository extends
        ElasticsearchRepository<SearchProduct, String> {

    Page<SearchProduct> findByName(@NotBlank String keyword, Pageable pageable);

    Page<SearchProduct> findByNameAndCategory(@NotBlank String keyword,
                                              @NotBlank String category,
                                              Pageable pageable);

    @Query("""
            {
                "match":{
                    "name": {
                        "query": "?0",
                        "fuzziness": "AUTO"
                    }
                }
            }""")
    Page<SearchProduct> findByNameFuzzy(String keyword, Pageable pageable);

    Page<SearchProduct> findByAutoName(String keyword, Pageable pageable);

    @Query("""
            {
                "match":{
                    "normalizedName": {
                        "query": "?0",
                        "fuzziness": "AUTO"
                    }
                }
            }""")
    Page<SearchProduct> findByNormalizedNameFuzzy(String keyword, Pageable pageable);
}
