# [AI ③] 완성 — concierge-service (RAG + WebFlux SSE)

| 항목 | 내용 |
| --- | --- |
| 브랜치 | `lectures/ai/step3-done` (구현 후 · 완성 코드) |
| 강의일 | Day 14 · 12/08 (화) |
| 이동 | 이전: `lectures/ai/step3` |

> **브랜치 규칙** — `stepN` = 구현 **전** 출발 코드, `stepN-done` = 구현 **후** 완성 코드.
> 수업은 `stepN`에서 시작하고, 막히면 언제든 `stepN-done`으로 체크아웃해 다음 단계에 합류하세요.
> ```bash
> git fetch origin && git checkout lectures/ai/step3-done
> ```

## 이 브랜치에서 달라진 것

기존 서비스(`product-service` 등)는 한 글자도 바뀌지 않았습니다. 모듈 하나가 추가됐습니다.

| 구성 | 위치 | 설명 |
| --- | --- | --- |
| 모듈 | `settings.gradle`, `concierge-service/build.gradle` | WebFlux + Spring AI Ollama, 포트 8087 |
| R (검색) | `client/ProductSearchClient` | WebClient 로 product-service `/products/search/hybrid` 호출 (top-k 5) |
| A (컨텍스트) | `client/CandidateProduct#toContextLine`, `application/ConciergeService#userPrompt` | 후보 상품을 `[상품 N] 이름 · 가격 · 상황 · 스타일 …` 한 줄씩, `[상품 목록]` / `[고객 질문]` 구획 |
| G (생성) | `application/ConciergeService` | 시스템 프롬프트로 "목록 안의 상품만" 제약 + "찾지 못했어요" 탈출구, `call()` / `stream()` |
| API | `presentation/ConciergeController` | `POST /concierge/ask`, `GET /concierge/stream` (SSE: `token` … `done`) |
| 화면 (옵션) | `src/main/resources/static/index.html` | `EventSource` 로 스트림을 받아 한 글자씩 찍는 최소 화면 |

## 실행

```bash
./gradlew :config-server:bootRun        # :8888
./gradlew :discovery-server:bootRun     # :8761
./gradlew :product-service:bootRun      # :8081
./gradlew :concierge-service:bootRun    # :8087 — 로그에 "Netty started" 확인

# 한 번에 받기
curl -X POST localhost:8087/concierge/ask -H 'Content-Type: application/json' \
  -d '{"question": "결혼식 하객으로 입을 10만원대 원피스 추천해줘"}'

# 스트리밍 (SSE) — -N: 버퍼링 없이 도착하는 대로 출력
curl -N -G "localhost:8087/concierge/stream" --data-urlencode "question=결혼식 하객으로 입을 10만원대 원피스 추천해줘"

# 첫 바이트까지의 시간 비교 (/ask 는 전체 시간과 거의 같고, /stream 은 크게 줄어든다)
curl -N -s -o /dev/null -w "첫 바이트: %{time_starttransfer}s / 전체: %{time_total}s\n" \
  -G "localhost:8087/concierge/stream" --data-urlencode "question=결혼식 하객으로 입을 원피스 추천해줘"
```

브라우저 화면: http://localhost:8087/ · 요청 모음: `concierge-service/concierge.http`

## Gateway 경유로 확인하기 (데모)

Gateway 라우트는 config-server 가 배달하는 설정 저장소(`msa-config-repo`)의 `gateway-server.yml` 에 있습니다. 아래 라우트를 추가하고 Gateway 를 재시작하면, 응답 타임아웃(10초)을 넘기는 답변도 `/concierge/stream` 은 끊기지 않는 것을 볼 수 있습니다.

```yaml
            - id: concierge-route
              uri: http://localhost:8087        # Eureka 미등록이라 lb:// 가 아니라 고정 주소
              predicates:
                - Path=/concierge/**
```

```bash
./gradlew :gateway-server:bootRun       # :8000
curl -N -G "localhost:8000/concierge/stream" --data-urlencode "question=목록의 상품을 하나씩 자세히 비교해줘"
```

> 응답에 **근거 상품**은 아직 없습니다 → 과제 HW17 (`homework/ai-2`).

## 📝 과제와의 관계

**과제 HW17** (`homework/ai-2`)의 정답 예시는 `homework/ai-2-solution` 브랜치에 있습니다.
