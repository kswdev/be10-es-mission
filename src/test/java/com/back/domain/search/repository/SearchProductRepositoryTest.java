package com.back.domain.search.repository;

import com.back.config.TestContainersConfiguration;
import com.back.domain.search.document.SearchProduct;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.elasticsearch.test.autoconfigure.DataElasticsearchTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.IndexOperations;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.data.elasticsearch.core.query.Query;
import org.springframework.data.elasticsearch.core.query.StringQuery;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@Slf4j
@Import(TestContainersConfiguration.class)
@DataElasticsearchTest
@DisplayName("[테스트 컨테이너] SearchProductRepository - normalizedName 쿼리 실험")
class SearchProductRepositoryTest {

    @Autowired
    private SearchProductRepository searchProductRepository;

    @Autowired
    private ElasticsearchOperations elasticsearchOperations;

    private String mechanicalKeyboardId;
    private String wirelessKeyboardId;

    @BeforeEach
    void setup() {
        IndexOperations indexOps = elasticsearchOperations.indexOps(SearchProduct.class);
        if (!indexOps.exists()) {
            indexOps.createWithMapping();
        }

        mechanicalKeyboardId = UUID.randomUUID().toString();
        wirelessKeyboardId = UUID.randomUUID().toString();

        SearchProduct mechanicalKeyboard = new SearchProduct(
                mechanicalKeyboardId, "키보드 기계식", "키보드 기계식", "키보드 기계식", "기계식 키보드 설명", "테스트카테고리");

        SearchProduct wirelessKeyboard = new SearchProduct(
                wirelessKeyboardId, "무선 키보드", "무선 키보드", "무선 키보드", "무선 키보드 설명", "테스트카테고리");

        searchProductRepository.saveAll(List.of(mechanicalKeyboard, wirelessKeyboard));
        indexOps.refresh();
    }

    @AfterEach
    void tearDown() {
        searchProductRepository.deleteById(mechanicalKeyboardId);
        searchProductRepository.deleteById(wirelessKeyboardId);
        elasticsearchOperations.indexOps(SearchProduct.class).refresh();
    }

    @Test
    @DisplayName("쿼리 DSL을 직접 바꿔가며 '키볻드' 오타 매칭 실험")
    void when_search_with_custom_query_then_inspect_matches() {
        // given
        String queryJson = """
                {
                    "match": {
                        "normalizedName": {
                            "query": "키볻드",
                            "fuzziness": "1"
                        }
                    }
                }""";

        Query query = new StringQuery(queryJson);

        // when
        SearchHits<SearchProduct> hits = elasticsearchOperations.search(query, SearchProduct.class);

        // then
        hits.forEach(hit -> log.info("매칭됨: {}", hit.getContent().getName()));

        assertThat(hits.stream().map(hit -> hit.getContent().getName()).toList())
                .contains("키보드 기계식", "무선 키보드");
    }
}
