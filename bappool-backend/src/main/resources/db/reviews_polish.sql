-- =====================================================================
-- 샘플 후기 문장 다듬기 (시연용)
-- 실행 순서: schema.sql → data.sql → photos.sql → reviews_polish.sql  (여러 번 실행해도 결과 같음)
-- 1) 모든 후기에 반복되던 틀 문장 제거
-- 2) 마침표 없이 붙어 있던 문장 사이에 마침표 넣기 ("좋아요 튀김이" → "좋아요. 튀김이")
-- 3) 시연할 가게 4곳(1 밥풀식당, 3 로스터리 온, 9 하이볼 바, 10 텐동 하나)의
--    상세 화면 맨 위(신뢰도순 상위 4개) 후기를 자연스러운 문장으로 교체
-- 점수·별점은 바꾸지 않음. 문장만 바뀜.
-- =====================================================================
USE bappool;
SET SQL_SAFE_UPDATES = 0;

-- 1) 틀 문장 제거
UPDATE reviews
SET content = TRIM(REPLACE(content, '메뉴 구성과 회전율, 응대까지 전반적으로 꼼꼼히 보고 남긴 후기입니다.', ''))
WHERE content LIKE '%꼼꼼히 보고 남긴 후기입니다.%';

-- 2) "~요 다음문장" → "~요. 다음문장"
UPDATE reviews
SET content = REGEXP_REPLACE(content, '요 ([가-힣0-9])', '요. $1')
WHERE content REGEXP '요 [가-힣0-9]';

-- 3) 시연 가게 상위 후기 교체 (상세 화면 기본 정렬과 같은 순서: 신뢰도 → 도움돼요 → 최신)
UPDATE reviews rv
JOIN (
  SELECT r.review_id, r.restaurant_id,
         ROW_NUMBER() OVER (PARTITION BY r.restaurant_id
                            ORDER BY t.trust_score DESC, r.helpful_count DESC, r.created_at DESC) AS rn
  FROM reviews r
  LEFT JOIN user_trust t ON t.user_id = r.user_id
  WHERE r.restaurant_id IN (1, 3, 9, 10) AND r.status = 'VISIBLE'
) x ON x.review_id = rv.review_id AND x.rn <= 4
SET rv.content = CASE x.restaurant_id
  WHEN 10 THEN ELT(x.rn,
    '점심에 텐동 정식 먹었는데 새우랑 단호박 튀김이 주문 즉시 튀겨 나와서 끝까지 바삭했어요. 소스가 살짝 짠 편이라 밥을 조금 남겼네요.',
    '1인석이 따로 있어서 혼자 가기 편해요. 밥 많이 달라고 하니 넉넉하게 주셨고 장국도 같이 나와요.',
    '튀김옷이 얇아서 느끼하지 않아요. 12시 넘으면 줄이 생기니까 조금 일찍 가는 걸 추천해요.',
    '가격이 예전보다 조금 올랐지만 튀김 퀄리티를 생각하면 납득돼요. 붕장어 텐동이 제일 맛있었어요.')
  WHEN 9 THEN ELT(x.rn,
    '퇴근하고 친구랑 갔는데 하이볼이 너무 달지 않고 탄산이 세서 좋았어요. 가라아게랑 같이 시키기 딱 좋아요.',
    '조명이 어둡고 음악이 크지 않아서 대화하기 편해요. 생맥주도 잔까지 차갑게 나와요.',
    '안주 양이 생각보다 많아서 둘이서 세 개면 충분했어요. 다만 근처에 주차할 곳이 없어요.',
    '유자 하이볼 추천해요. 금요일 저녁엔 자리가 금방 차서 예약하고 가는 게 좋아요.')
  WHEN 3 THEN ELT(x.rn,
    '직접 로스팅한 원두라 그런지 핸드드립 향이 확실히 달라요. 자리 간격이 넓어서 노트북 작업하기도 좋았어요.',
    '바스크 치즈케이크가 너무 달지 않아서 커피랑 잘 어울려요. 오후엔 조용한 편이에요.',
    '라떼가 고소하고 우유 비린 맛이 없어요. 가격이 조금 올라서 아쉽지만 또 갈 것 같아요.',
    '창가 자리가 밝고 넓어요. 점심시간엔 근처 직장인이 몰려서 잠깐 기다렸어요.')
  WHEN 1 THEN ELT(x.rn,
    '혼밥하러 자주 가는 곳이에요. 1인석이 바 형태로 되어 있어서 눈치 안 보고 먹기 좋아요.',
    '돈카츠 정식 시켰는데 튀김이 바삭하고 밥이랑 국 리필이 돼서 배부르게 먹었어요.',
    '가성비 좋은 일식집 찾으면 여기예요. 점심 피크엔 웨이팅이 10분 정도 있었어요.',
    '직원분들이 친절하고 음식이 빨리 나와요. 소스가 조금 짠 편이라 따로 달라고 하면 좋아요.')
END;

SET SQL_SAFE_UPDATES = 1;

-- 확인: 0 이면 틀 문장이 남아 있지 않음
SELECT COUNT(*) AS 남은_틀문장 FROM reviews WHERE content LIKE '%꼼꼼히 보고 남긴 후기입니다.%';

-- 확인: 시연 가게 상위 후기
SELECT r.restaurant_id, rs.name, r.rating, LEFT(r.content, 60) AS content
FROM reviews r
JOIN restaurants rs ON rs.restaurant_id = r.restaurant_id
LEFT JOIN user_trust t ON t.user_id = r.user_id
WHERE r.restaurant_id IN (1, 3, 9, 10) AND r.status = 'VISIBLE'
ORDER BY r.restaurant_id, t.trust_score DESC, r.helpful_count DESC, r.created_at DESC;
