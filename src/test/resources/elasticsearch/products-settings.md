analysis                          ← 1뎁스: 텍스트 분석 설정 전체
│
├── analyzer                      ← 2뎁스: 완성품 (tokenizer + filter 조합)
│   ├── korean_index_analyzer     ← 3뎁스: 저장용
│   └── korean_search_analyzer    ← 3뎁스: 검색용
│
├── tokenizer                     ← 2뎁스: 부품 1, 문장을 토큰으로 쪼갬
│   ├── nori_tokenizer_mixed      ← 3뎁스: 복합명사를 쪼개고 원형도 남김
│   └── nori_tokenizer_discard    ← 3뎁스: 복합명사를 쪼개고 원형은 버림
│
└── filter                         ← 2뎁스: 부품 2, 쪼갠 토큰을 가공
└── synonym_graph_filter           ← 3뎁스: 동의어 추가