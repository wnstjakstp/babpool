-- =====================================================================
-- 가게·후기 사진을 picsum 랜덤 사진 → 우리 카테고리 사진으로 바꾸기
-- 사진 파일: bappool-front/public/food/{카테고리}{1~7}.jpg  (브라우저 주소 /food/...)
-- 실행 순서: schema.sql → data.sql → photos.sql  (여러 번 실행해도 결과 같음)
-- =====================================================================
USE bappool;
SET SQL_SAFE_UPDATES = 0;

-- 1) 가게 대표 사진: 카테고리 이름 + (가게번호를 7로 나눈 나머지 + 1)
--    category_id 1~9 → korean, japanese, chinese, western, asian, bunsik, cafe, bar, etc
UPDATE restaurants
SET thumbnail_url = CONCAT('/food/',
      ELT(category_id, 'korean','japanese','chinese','western','asian','bunsik','cafe','bar','etc'),
      MOD(restaurant_id, 7) + 1, '.jpg');

-- 2) 후기 사진: 같은 가게 안에서 대표 사진 다음 번호부터 차례로 배정
--    → 한 가게 후기 사진 6장까지는 대표 사진과도, 서로끼리도 겹치지 않음
UPDATE review_images ri
JOIN (
  SELECT ri2.image_id,
         r.category_id,
         MOD(MOD(r.restaurant_id, 7)
             + ROW_NUMBER() OVER (PARTITION BY r.restaurant_id ORDER BY ri2.image_id), 7) + 1 AS n
  FROM review_images ri2
  JOIN reviews rv     ON rv.review_id = ri2.review_id
  JOIN restaurants r  ON r.restaurant_id = rv.restaurant_id
) x ON x.image_id = ri.image_id
SET ri.url = CONCAT('/food/',
      ELT(x.category_id, 'korean','japanese','chinese','western','asian','bunsik','cafe','bar','etc'),
      x.n, '.jpg');

SET SQL_SAFE_UPDATES = 1;

-- 3) 확인: 아래 두 숫자가 모두 0 이면 성공 (picsum 이 남아 있지 않음)
SELECT
  (SELECT COUNT(*) FROM restaurants   WHERE thumbnail_url LIKE '%picsum%') AS 남은_가게_picsum,
  (SELECT COUNT(*) FROM review_images WHERE url           LIKE '%picsum%') AS 남은_후기_picsum;

-- 4) 샘플 확인: 강남구 가게 몇 곳의 대표 사진과 후기 사진
SELECT r.restaurant_id, r.name, r.thumbnail_url, ri.url AS review_image
FROM restaurants r
JOIN reviews rv       ON rv.restaurant_id = r.restaurant_id
JOIN review_images ri ON ri.review_id = rv.review_id
WHERE r.restaurant_id <= 3
ORDER BY r.restaurant_id, ri.image_id;
