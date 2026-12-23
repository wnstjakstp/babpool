# CLAUDE.md — 밥풀(POOL) 프로젝트 안내 (Claude Code용)

> Claude Code는 세션을 시작할 때 이 파일을 먼저 읽는다. 사람이 읽어도 되는 프로젝트 요약이다.
> 답변은 항상 **한국어**로 한다. 사용자는 Spring·Vue 입문자라서, 무엇을 왜 바꿨는지 짧게 설명한다.

## 1. 프로젝트 한 줄 요약
신뢰도 가중 평점 + AI 후기 요약 + RAG 맛집 챗봇을 가진 타베로그 스타일 맛집 서비스.
SSAFY 서울 17반 8팀 "김밥풀" (팀장 김준서, 팀원 김민서). **발표: 2026-12-24(목)**.

## 2. 지금 Claude Code에서 할 일 (범위)
- ✅ **프론트(`bappool-front`) 디자인 다듬기만** 한다: 레이아웃, 간격, 타이포, 색, 반응형(웹 1440 기준), 빈 상태·로딩·에러 화면, 접근성, 일관성.
- ❌ 백엔드(`bappool-backend`), AI 서버(`bappool-ai`) 코드는 **건드리지 않는다.**
- ❌ **API 계약을 바꾸지 않는다**: `src/api/index.js`의 URL, 요청/응답 필드 이름(`weightedScore`, `badge`, `collecting`, `trustLevel` 등)은 백엔드와 맞춰져 있다. 화면 표시만 바꾼다.
- ❌ 새 라이브러리 추가는 사용자에게 먼저 묻는다 (지금은 vue, vue-router, pinia, axios만 사용).
- 디자인 작업 중에는 `.env.local`의 `VITE_USE_MOCK=true`(가짜 데이터)로 확인해도 된다.
- 화면 확인은 Playwright MCP로 `http://localhost:5173`을 열어서 스크린샷을 보며 한다.

## 3. 디자인 방향
- 키 컬러: 노랑·주황 계열. 토큰은 `src/assets/main.css`의 `:root` (`--brand #f2781c`, `--gold #f5a524`, 회색 `--gray-*`, `--ink`, 라운드 `--r-*`, 그림자 `--sh-*`). **색·간격은 토큰을 쓰고 하드코딩하지 않는다.**
- 폰트: Pretendard (`index.html`에서 CDN).
- 웹 1440px 비율 기준. 홈은 카카오맵 지도 + 구(區) 선택이 첫 화면.
- 점수 표시 규칙: `badge` HONOR(4.0↑, 금색 계열)·RECOMMENDED(3.5↑)·NORMAL(3.0↑)·BELOW, `collecting=true`면 점수 대신 "평가 수집 중".
- 카카오맵 키(`VITE_KAKAO_MAP_KEY`)가 비어 있으면 목업 지도가 나온다. 정상.

## 4. 폴더 구조
```
bappool/
├─ CLAUDE.md            ← 이 파일
├─ bappool-front/       Vue 3 + Vite 7 + vue-router 4 + Pinia 3 + axios   → http://localhost:5173
│   ├─ src/main.js, App.vue
│   ├─ src/router/index.js     화면 주소, 로그인 가드(meta.auth / meta.guest)
│   ├─ src/stores/auth.js      로그인 사용자(Pinia). 앱 시작 때 GET /api/auth/me
│   ├─ src/stores/chat.js      챗봇 대화 보관(Pinia + sessionStorage). 상세에 갔다 와도 대화 유지
│   ├─ src/api/http.js         axios(baseURL '/api', withCredentials), USE_MOCK 분기, 오류 정규화
│   ├─ src/api/index.js        모든 API 함수 (authApi, userApi, metaApi, restaurantApi, reviewApi, uploadApi, aiApi)
│   ├─ src/api/mock/           백엔드 없이 동작하는 가짜 서버 (db.js, server.js)
│   ├─ src/views/              HomeMapView, RestaurantListView, RestaurantDetailView, ReviewFormView,
│   │                          ChatView, MyPageView, LoginView, SignupView, AuthShell, NotFoundView
│   ├─ src/components/         AppNav, KakaoMap, RegionPicker, PreviewCard, RestaurantCard, RestaurantRow,
│   │                          ReviewItem, ScoreBadge, TrustLevel, StarRating, RatingBasisModal, EmptyState, Icon, ToastHost
│   ├─ src/utils/              score.js(배지·등급), format.js, marker.js
│   └─ vite.config.js          /api, /uploads → localhost:8080 프록시
├─ bappool-backend/     Spring Boot 3.3.5 + MyBatis + MySQL(9.2, Homebrew) → http://localhost:8080
│   ├─ 기능 폴더: user, restaurant, review, rating, ai, meta, upload, admin, common
│   ├─ resources/application.yml (+ application-local.yml: DB 계정, Git 제외)
│   ├─ resources/mapper/*.xml (SQL), resources/db/schema.sql·data.sql
│   └─ Swagger UI: http://localhost:8080/swagger-ui.html
└─ bappool-ai/          FastAPI (후기 요약, 챗봇) → http://localhost:8000 (스프링만 호출)
```

## 5. 실행 방법
```bash
# MySQL (Homebrew)
brew services start mysql          # root / root, DB 이름 bappool

# 백엔드: IntelliJ에서 BappoolApplication 실행 (JDK 17 필수. JDK 25는 Lombok 오류)

# 프론트
cd bappool-front && npm install && npm run dev      # .env.local 바꾸면 재시작 필요

# AI 서버 (선택)
cd bappool-ai && source .venv/bin/activate && uvicorn app.main:app --reload --port 8000
```
테스트 계정: `junseo@bappool.com` / `pool1234` (관리자: `admin@bappool.com` / `pool1234`)

## 6. API 현황 (스프링 37개)
- 코드 있음 34개: 회원 U01~U09, 구·카테고리 M01~M02, 음식점 S01~S04, 찜 S06~S08, 후기 R01~R08, 업로드 F01, AI01~AI03, 관리자 ADM03~ADM06
- 찜 완료(민서): S06·S07 `POST/DELETE /api/restaurants/{id}/favorite`, S08 `GET /api/users/me/favorites`
- 지도 범위 완료(준서): S04 `GET /api/restaurants/in-bounds`
- 선택 3개: S05 nearby, ADM01·ADM02
- 해결됨: 목록(S01)·지도(S04) 응답에도 `favorite` 값이 채워짐 (로그인 세션 기준, 비로그인은 false)
- 오류 응답 형식: `{code, message, fieldErrors}` → `http.js`가 `message`를 토스트로 보여줌
- 상세 명세: Claude Doc "밥풀 API 총정리와 역할 분담"

## 7. 역할 분담
- 준서: 회원(U01~U04, U06)·구/카테고리·음식점(S01~S05)·후기(R01~R08)·업로드, 전체 연동, 발표 노트북 세팅
- 민서: U05·U07~U09(마이페이지), 찜(S06~S08), AI(AI01~AI03, FastAPI·GMS 키), 관리자
- 화면도 자기 API를 쓰는 화면을 맡는다.

## 8. Git 규칙
- `main`(발표 최종) ← `develop`(통합) ← `feature/junseo`, `feature/minseo`(개인 작업)
- 작업 시작: `git switch develop && git pull && git switch feature/junseo && git merge develop`
- 기능 하나 끝나면 PR로 develop에 합친다 (개인 브랜치는 지우지 않음). main은 발표 직전 한 번.
- **절대 커밋 금지**: `application-local.yml`, `.env`, `.env.local`, GMS/카카오 키 (레포가 public)
- 커밋 메시지: `feat:`, `fix:`, `style:`(디자인), `docs:` 접두어 + 한국어 설명

## 9. 진행 상황 (2026-12-23 기준)
- [x] DB 구축(15테이블, 가게 250·후기 1584·회원 56), 스프링 실행 확인, Swagger 추가
- [x] Vue 전체 화면 1차 완성 (mock 모드 동작)
- [x] FastAPI AI 서버 + 스프링 연동 코드 (mock 모드 테스트 통과, GMS 키 대기)
- [x] 프론트 디자인 다듬기 (접근성·대비·탭 제목 포함). 화면 캡처 13장은 `docs/screens/`
- [x] S06~S08 찜 구현
- [x] S04 지도 범위, 목록·지도 찜 여부 표시 구현
- [x] `VITE_USE_MOCK=false`로 전체 화면 실서버 연결 확인 (12/23, 프론트 수정 반영)
- [ ] 백엔드 수정 확인: 업로드 사진 404, 후기 `helpedByMe`, 목록 `badge` 필터, 챗봇 `conditions`
- [ ] GMS 키 → AI 요약 일괄 생성 → 챗봇 확인
- [ ] 발표 리허설 (시연 순서: 홈 지도 → 상세(점수 근거·AI 요약) → 후기 작성(점수 변화) → 챗봇 → 마이페이지)
