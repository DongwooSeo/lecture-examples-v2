# [AI ③] RAG 쇼핑 컨시어지와 SSE 스트리밍

| 항목 | 내용 |
| --- | --- |
| 브랜치 | `lectures/ai/step3` (구현 전 · 출발 코드) |
| 강의일 | Day 14 · 12/08 (화) 14:00~19:00 |
| 이동 | 이전: 하이브리드 검색 완성 코드 (`lectures/ai/step1-done`) · 다음: `lectures/ai/step3-done` |

> **브랜치 규칙** — `stepN` = 구현 **전** 출발 코드, `stepN-done` = 구현 **후** 완성 코드.
> 수업은 `stepN`에서 시작하고, 막히면 언제든 `stepN-done`으로 체크아웃해 다음 단계에 합류하세요.
> ```bash
> git fetch origin && git checkout lectures/ai/step3
> ```

## 이 브랜치는?

하이브리드 검색까지 완성된 상태입니다(`lectures/ai/step1-done` 과 같은 코드). 오늘은 그 위에 **질문에 답하는 컨시어지**를 올립니다.

> 동기 LLM 호출은 수십 초가 걸려 Gateway 타임아웃(504)에 걸리고 스레드를 붙잡습니다. 그래서 새 서비스는 **WebFlux + SSE** 로 만듭니다.

## 오늘 수업에서 하는 것

| 시간 | 내용 |
| --- | --- |
| 14:00~15:30 | (개념) RAG 구조 (검색 → 컨텍스트 구성 → 생성), 환각과 근거 제시, 컨텍스트 길이와 비용, 504 재현 데모 |
| 15:40~16:00 | Step 0 — 환경 기동 + Before 기록 (검색 없이 LLM 에게 직접 물어본 답변 3개 저장) |
| 16:00~17:10 | Step 1 — `concierge-service`(:8087, WebFlux) 신설 — WebClient 로 하이브리드 검색 호출(R) → 상품 목록 프롬프트 조립(A) → ChatClient 생성(G) → `POST /concierge/ask` |
| 17:20~18:10 | Step 2 — SSE 스트리밍 `GET /concierge/stream` (`token` … `done`), Gateway 경유 비교 |
| 18:10~18:45 | Step 3 — 같은 질문 3개를 "검색 없이 LLM" vs "RAG" 로 비교해 환각 표 작성 |
| 18:45~19:00 | Step 4 — 팀별 공유 + 정리 + 과제 안내 |

### 오늘 새로 만드는 파일 (기존 서비스는 바뀌지 않습니다)

```
settings.gradle                                   [수정] include 'concierge-service'
concierge-service/build.gradle                    [신규] webflux + Spring AI Ollama
concierge-service/src/main/resources/application.yml   [신규] 포트 8087, 챗 모델, product-base-url, top-k
concierge/ConciergeServiceApplication.java        [신규]
concierge/client/CandidateProduct.java            [신규] 근거로 쓸 필드 + toContextLine()
concierge/client/ProductSearchClient.java         [신규] R — WebClient 로 하이브리드 검색 호출
concierge/application/ConciergeAnswer.java        [신규] 응답 record
concierge/application/ConciergeService.java       [신규] A·G — 시스템 프롬프트, userPrompt(), ask(), stream()
concierge/presentation/ConciergeController.java   [신규] POST /concierge/ask, GET /concierge/stream
```

## 사전 준비

```bash
ollama list                                   # exaone3.5:2.4b, bge-m3
cd infrastructure && docker compose up -d     # ES (검색 수업 때 그대로 — 인덱스를 지우지 않았다면 start 만)
./gradlew :config-server:bootRun              # :8888
./gradlew :discovery-server:bootRun           # :8761
./gradlew :product-service:bootRun            # :8081 — 하이브리드 검색 API 제공

# 오늘의 R(검색)이 살아 있는지 확인
curl -G "localhost:8081/products/search/hybrid" --data-urlencode "keyword=결혼식 하객룩" --data-urlencode "size=5"
```

> 어제(12/07) HW15 에서 준비한 **질문 10개**를 오늘 그대로 씁니다.

## 📝 오늘의 과제 (내일 오전)

| 과제 | 마감 | 시작 브랜치 | 검증 |
| --- | --- | --- | --- |
| **HW17** RAG 답변에 근거 상품 붙이기 + 환각 비교 | 12/10 (목) 13:30 | `homework/ai-2` | 브랜치 README 의 완료 기준 |

과제 내용 · 완료 기준 · 제출 방법은 **시작 브랜치의 README** 에 있습니다.
```bash
git fetch origin && git checkout homework/ai-2
```

> 12/09 (수) 오전은 평가 2회차 대비일입니다 (HW16, 선택: SearchIntent 연결).
