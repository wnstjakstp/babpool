# 밥풀(POOL) · 신뢰도 가중 평점과 AI 요약 맛집 서비스

SSAFY 서울 17반 8팀 김밥풀 (김준서 · 김민서)

```
bappool/
├─ bappool-backend/   Spring Boot 3 + MyBatis + MySQL  → http://localhost:8080
│   └─ src/main/resources/db/   schema.sql, data.sql (DB 만드는 설명서)
└─ bappool-front/     Vue 3 + Vite                      → http://localhost:5173
```

## 처음 받는 사람 (clone 후 한 번)

```bash
git clone <저장소 주소>
cd bappool
```

1. **DB**: MySQL Workbench에서 `bappool-backend/src/main/resources/db/schema.sql` → `data.sql` 순서로 실행
2. **백엔드**: IntelliJ에서 `bappool-backend/pom.xml`을 프로젝트로 열기 → `application-local.yml.example`을 복사해 `application-local.yml` 만들고 DB 비밀번호 입력 → `BappoolApplication` 실행
3. **프론트**: 터미널에서
   ```bash
   cd bappool-front
   npm install
   cp .env.example .env.local   # VITE_USE_MOCK=false 로 바꾸면 백엔드와 연결
   npm run dev
   ```
4. 브라우저에서 http://localhost:5173

## 매일 작업 흐름

```bash
git checkout develop && git pull          # 아침: 최신 받기
git checkout -b feature/review-crud        # 기능마다 브랜치
# ... 작업 ...
git add . && git commit -m "feat: R02 후기 작성"
git push -u origin feature/review-crud     # GitLab에서 develop 으로 Merge Request
```

- 브랜치: `main`(발표용) ← `develop`(통합) ← `feature/영역-기능`
- 담당 나누기: 준서 user·review·rating, 민서 restaurant·meta·ai·admin. `common`, `schema.sql`을 고칠 땐 먼저 말하기
- 절대 올리지 않기: `application-local.yml`, `.env.local`, GMS 키, 카카오 키 (.gitignore에 이미 있음)
