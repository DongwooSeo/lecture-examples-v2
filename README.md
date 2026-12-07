# [AI ②] 완성 — 검색에 AI 통합 (AI 색인 파이프라인 + 하이브리드 검색)

| 항목 | 내용 |
| --- | --- |
| 브랜치 | `lectures/ai/step2-done` (구현 후 · 완성 코드) |
| 이동 | 이전: `lectures/ai/step2` · 다음: `lectures/ai/step3` (RAG · SSE 스트리밍) |

> **브랜치 규칙** — `stepN` = 구현 **전** 출발 코드, `stepN-done` = 구현 **후** 완성 코드.
> ```bash
> git fetch origin && git checkout lectures/ai/step2-done
> ```

## 이 브랜치는?

**하이브리드 검색까지** 완성된 상태입니다 (`lectures/ai/step1-done` 과 같은 코드).
RAG 쇼핑 컨시어지(`concierge-service`)는 여기에 없습니다 — `lectures/ai/step3` 에서 시작해 `lectures/ai/step3-done` 에서 완성합니다.

| 구성 | 위치 | 설명 |
| --- | --- | --- |
| 색인 파이프라인 | `product-service` `infrastructure/ai`, `infrastructure/search/ProductIndexer` | 상품 등록 → AFTER_COMMIT → 속성 추출(Structured Output) + 임베딩 → ES 색인 |
| 백필 | `POST /products/search/internal/reindex` | 전 상품에 속성·벡터 채우기 |
| 검색 | `GET /products/search`, `/semantic`, `/hybrid` | 키워드 / kNN / RRF 하이브리드 |

## 실행

```bash
ollama list                                   # exaone3.5:2.4b, bge-m3
cd infrastructure && docker compose up -d     # ES + Kibana
./gradlew :config-server:bootRun              # :8888
./gradlew :discovery-server:bootRun           # :8761
./gradlew :product-service:bootRun            # :8081

curl -G "localhost:8081/products/search/hybrid" --data-urlencode "keyword=결혼식 하객룩"
```

> 다음 AI ③ (RAG · SSE 스트리밍) 수업은 `lectures/ai/step3` 에서 시작합니다.
