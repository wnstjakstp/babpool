# 밥풀(POOL) 백엔드 스타터 키트

Spring Boot 3.3 · Java 17 · MyBatis · MySQL 8 · 세션 로그인

## 1. 처음 한 번 (둘 다)
1. MySQL Workbench 에서 `src/main/resources/db/schema.sql` 실행 → `data.sql` 실행
   - 회원 56명(관리자 `admin@bappool.com`), 음식점 250곳, 후기 1,584개, 사진 904장(가상 URL), 도움돼요 3,366개
   - 모든 계정 비밀번호: `pool1234`
2. `src/main/resources/application-local.yml.example` → `application-local.yml` 로 복사하고 DB 계정·GMS 키 입력 (깃에 안 올라감)
3. IntelliJ 에서 `BappoolApplication` 실행 → 처음 실행 때 점수 표가 비어 있으면 전체 재계산이 자동으로 한 번 돈다
4. 확인: `GET http://localhost:8080/api/restaurants?districtId=1&sort=score`
5. 단위 테스트: IntelliJ Maven 탭 → Lifecycle → test, 또는 `WeightedRatingCalculatorTest` 실행 (명세서 예시 3.51 검증)

## 2. 구현 상태
| 상태 | API |
|---|---|
| 완료 | U01~U09(U06 재계산 TODO), G01~G02, S01~S03, R01~R08, F01, AI01, ADM03~ADM06 |
| 자리만 (NOT_IMPLEMENTED, 501) | S04 S05 (지도), S06~S08 (찜), AI02 AI03 (챗봇), ADM01 ADM02 (음식점 등록·수정) |

`throw new ApiException(ErrorCode.NOT_IMPLEMENTED)` 를 검색하면 남은 일이 다 나온다.

## 3. 패키지
```
common      세션 로그인(@LoginUser), 오류 형식, CORS, 업로드 경로
user        회원가입·로그인·내 정보                 (김준서)
meta        구·카테고리                            (김민서)
restaurant  목록·검색·상세 (+지도·찜 TODO)          (김민서)
review      후기 CRUD·도움돼요·신고                 (김준서)
rating      신뢰도 T·가중 평점 R·배치·근거          (김준서)  ← 핵심
upload      사진 업로드                            (김민서)
ai          GMS 호출·AI 요약 (+챗봇 TODO)           (김민서)
admin       신고 처리·재계산 (+음식점 등록 TODO)     (공동)
```
