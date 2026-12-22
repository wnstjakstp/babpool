# 밥풀(POOL) 프론트엔드

Vue 3 + Vite + Vue Router + Pinia + axios. 화면은 Figma 프로토타입 v3(01~11)과 1:1로 맞춰져 있다.

## 실행

Node.js 20 이상이 필요하다 (`node -v`로 확인, 없으면 nodejs.org에서 LTS 설치).

```bash
cd bappool-front
npm install            # 처음 한 번 (node_modules 생성)
cp .env.example .env.local
npm run dev            # http://localhost:5173
```

### 모드 두 가지 (`.env.local`)

| 설정 | 동작 | 언제 |
|---|---|---|
| `VITE_USE_MOCK=true` | 브라우저 안의 가짜 서버(`src/api/mock`)가 응답. 스프링 없이 모든 화면이 동작 | 화면 작업할 때, 백엔드가 아직 안 될 때 |
| `VITE_USE_MOCK=false` | `/api` 요청이 vite 프록시를 거쳐 스프링(8080)으로 감 | 통합 테스트, 시연 |

`.env.local`을 바꾼 뒤에는 `npm run dev`를 껐다 켜야 한다.

### 카카오맵

1. https://developers.kakao.com → 내 애플리케이션 → 애플리케이션 추가
2. 앱 키 → **JavaScript 키** 복사
3. 플랫폼 → Web → 사이트 도메인에 `http://localhost:5173` 등록
4. `.env.local`의 `VITE_KAKAO_MAP_KEY=` 뒤에 붙여 넣기

키가 없거나 틀리면 같은 동작(드래그·줌·범위 검색)을 하는 **목업 지도**로 자동 전환된다.

시연 계정(mock): `junseo@bappool.com` / `pool1234`

## 폴더 구조

```
src/
├─ main.js              앱 시작 (Pinia, Router, 전역 CSS)
├─ App.vue              상단 메뉴 + 화면 자리(RouterView) + 토스트
├─ router/index.js      주소 ↔ 화면. 로그인 필요한 화면은 meta.auth
├─ api/
│  ├─ http.js           axios 하나 (baseURL /api, 쿠키 포함, 오류 모양 통일, mock 전환)
│  ├─ index.js          API 명세서 한 줄 = 함수 하나 (U01, S01, R02 …)
│  └─ mock/             가짜 서버 (db.js 데이터, server.js 라우트)
├─ stores/              auth(로그인 사용자), toast
├─ composables/         kakaoLoader (SDK 한 번만 로드)
├─ utils/               score(배지·점수 표시), marker(지도 핀 HTML), format
├─ components/          KakaoMap, RestaurantRow/Card, ScoreBadge, TrustLevel, StarRating,
│                       RegionPicker, PreviewCard, ReviewItem, RatingBasisModal, EmptyState, Icon …
├─ views/               화면 (아래 표)
└─ assets/main.css      디자인 토큰(색·모서리·그림자)과 공통 클래스(.btn .chip .card .input)
```

| 화면 | 파일 | 주소 | 쓰는 API |
|---|---|---|---|
| 01~03 홈·마커 선택·지역 선택 | HomeMapView | `/` | S04, G01, G02, AI01 |
| 04 음식점 목록 | RestaurantListView | `/restaurants` | S01, S06, S07 |
| 05 상세 / 06 왜 이 점수 | RestaurantDetailView + RatingBasisModal | `/restaurants/:id` | S02, R01, AI01, S03, R05~R08 |
| 07 후기 작성·수정 | ReviewFormView | `/restaurants/:id/review`, `/reviews/:id/edit` | F01, R02, R03, R04 |
| 08 AI 챗봇 | ChatView | `/chat` | AI02 |
| 09 마이페이지 | MyPageView | `/me` | U04, U08, U09, S08 |
| 10·11 로그인·회원가입 | LoginView, SignupView | `/login`, `/signup` | U01, U02 |

## 백엔드와 맞춰야 하는 것

- 아직 키트에서 501인 API: **S04 in-bounds**(홈 지도에 필요), S05, S06~S08, AI02. mock에서는 동작한다.
- S01의 `badge` 파라미터(POOL 명예만)는 백엔드에서 무시돼도 화면은 깨지지 않는다.
- 응답 필드 이름은 API 명세서(camelCase)와 같다. 이름이 다르면 화면에 빈칸이 생기니 명세서를 기준으로 맞춘다.
