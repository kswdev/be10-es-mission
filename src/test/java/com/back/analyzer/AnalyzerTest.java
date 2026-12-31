package com.back.analyzer;


import org.junit.jupiter.api.Test;

import java.text.Normalizer;

import static org.assertj.core.api.Assertions.assertThat;

public class AnalyzerTest {

    @Test
    void normalizerTest() {
        String keyboard = Normalizer.normalize("키보드", Normalizer.Form.NFD);

        // 눈에 보이진 않지만 노말라이즈하면 분해됐다고 함
        assertThat("키보드").hasSize(3);
        assertThat(keyboard).hasSize(6);
    }
}
