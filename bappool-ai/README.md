# 밥풀 AI 서버 (FastAPI)

후기 요약(F19)과 RAG 맛집 챗봇(F20)을 맡는 Python 서버. **스프링만 이 서버를 부르고**, 브라우저(Vue)는 직접 부르지 않는다.
DB도 없다. 스프링이 DB에서 꺼낸 후기·후보 가게를 보내면 GMS(LLM)로 처리해서 JSON으로 돌려준다.

```
Vue(5173) ──▶ Spring(8080) ──▶ FastAPI(8000) ──▶ SSAFY GMS
                  │
                MySQL
```

## 실행

```bash
cd bappool-ai
python3 -m venv .venv
source .venv/bin/activate          # Windows: .venv\Scripts\activate
pip install -r requirements.txt
cp .env.example .env               # GMS_KEY 를 채우면 실제 LLM, 비워 두면 mock 모드
uvicorn app.main:app --reload --port 8000
```

- http://localhost:8000/health → `{"status":"ok","mode":"mock"}` 이면 실행 성공 (키를 넣으면 `"gms"`)
- http://localhost:8000/docs → 모든 API를 브라우저에서 바로 눌러볼 수 있는 Swagger 화면
- 테스트: `pip install pytest httpx && python -m pytest -q`

## API

| 메서드·경로 | 누가 부르나 | 하는 일 |
|---|---|---|
| `POST /ai/summary` | SummaryService (ADM06, 매일 04:00) | 후기 최대 30개 → `{oneLine, pros, cons, menus, keywords, model}` |
| `POST /ai/chat/parse` | ChatService ① | 질문 → 검색 조건 `{district, category, maxPrice, keywords, nearMe}` |
| `POST /ai/chat/answer` | ChatService ③ | 후보 가게 문단 → 임베딩 유사도 + 밥풀 점수로 상위 5곳 → 추천 답변 `{answer, recommendations[{restaurantId, reason}]}` |
| `GET /health` | 사람 | 상태·모드 확인 |

## 챗봇이 한 번 답하는 흐름

1. **Spring** 세션 준비, 최근 대화 6개 조회
2. **FastAPI /parse** 질문에서 조건 뽑기 (구·카테고리는 DB 목록 안에서만 고르게 하고, 목록에 없으면 버림)
3. **Spring** 조건으로 SQL 후보 40곳 조회 (없으면 카테고리 → 구 순서로 조건을 풀어서 다시), 가게마다 문단(doc) 만들기
4. **FastAPI /answer** `최종 = 0.6 × 유사도 + 0.4 × (밥풀 점수 − 1) ÷ 4` (평가 수집 중 × 0.8)로 상위 5곳 → LLM이 그 안에서만 최대 3곳 추천
5. **Spring** 추천 id가 후보 안에 있는지 다시 확인, 점수·가격은 DB 값으로 채워 응답 (N12), chat_messages 저장

## 구조화 출력 검증

LLM 응답은 `app/schemas.py`의 Pydantic 모델로 검증한다. 형식이 틀리면 오류 내용을 알려주고 **한 번 더** 요청하고, 그래도 틀리면 503을 돌려준다.
스프링은 503을 받으면 `AI_UNAVAILABLE("잠시 후 다시 시도해 주세요")`로 바꿔 화면에 보낸다.

## 파일

```
app/
├─ main.py          FastAPI 앱, 라우터 등록, /health
├─ config.py        .env 읽기 (GMS_KEY 없으면 mock)
├─ llm.py           GMS 호출: chat_json(검증·재시도), embed(캐시), cosine
├─ schemas.py       요청·응답 모양 (스프링과 같은 camelCase)
├─ routers/summary.py, routers/chat.py
└─ prompts/         summary.txt, chat_parse.txt, chat_answer.txt  ← 말투·규칙은 여기만 고치면 됨
tests/test_api.py   mock·LLM 모드 검증
```
