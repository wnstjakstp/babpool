-- 밥풀(POOL) DDL (MySQL 8). MySQL Workbench 에서 이 파일 → data.sql 순서로 실행.
DROP DATABASE IF EXISTS bappool;
CREATE DATABASE bappool DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE bappool;


CREATE TABLE users (
  user_id BIGINT NOT NULL AUTO_INCREMENT COMMENT '회원ID',
  email VARCHAR(100) NOT NULL COMMENT '이메일',
  password_hash VARCHAR(100) NOT NULL COMMENT '비밀번호해시',
  nickname VARCHAR(30) NOT NULL COMMENT '닉네임',
  role VARCHAR(10) NOT NULL DEFAULT 'USER' COMMENT '권한',
  profile_image_url VARCHAR(300) NULL COMMENT '프로필사진',
  created_at DATETIME NOT NULL COMMENT '가입일시',
  updated_at DATETIME NOT NULL COMMENT '수정일시',
  deleted_at DATETIME NULL COMMENT '탈퇴일시',
  PRIMARY KEY (user_id),
  UNIQUE KEY uk_users_email (email),
  UNIQUE KEY uk_users_nickname (nickname)
) COMMENT '회원';

CREATE TABLE districts (
  district_id INT NOT NULL AUTO_INCREMENT COMMENT '구ID',
  city VARCHAR(20) NOT NULL COMMENT '시도',
  name VARCHAR(20) NOT NULL COMMENT '구이름',
  center_lat DECIMAL(10,7) NOT NULL COMMENT '중심위도',
  center_lng DECIMAL(10,7) NOT NULL COMMENT '중심경도',
  PRIMARY KEY (district_id)
) COMMENT '구';

CREATE TABLE categories (
  category_id INT NOT NULL AUTO_INCREMENT COMMENT '카테고리ID',
  name VARCHAR(20) NOT NULL COMMENT '카테고리명',
  sort_order INT NOT NULL DEFAULT 0 COMMENT '정렬순서',
  PRIMARY KEY (category_id)
) COMMENT '카테고리';

CREATE TABLE restaurants (
  restaurant_id BIGINT NOT NULL AUTO_INCREMENT COMMENT '음식점ID',
  name VARCHAR(100) NOT NULL COMMENT '상호',
  district_id INT NOT NULL COMMENT '구ID',
  category_id INT NOT NULL COMMENT '카테고리ID',
  road_address VARCHAR(200) NOT NULL COMMENT '도로명주소',
  lat DECIMAL(10,7) NOT NULL COMMENT '위도',
  lng DECIMAL(10,7) NOT NULL COMMENT '경도',
  phone VARCHAR(20) NULL COMMENT '전화',
  opening_hours VARCHAR(200) NULL COMMENT '영업시간',
  price_level TINYINT NOT NULL COMMENT '가격대1to4',
  thumbnail_url VARCHAR(300) NULL COMMENT '대표사진',
  status VARCHAR(10) NOT NULL DEFAULT 'OPEN' COMMENT '상태',
  source VARCHAR(10) NOT NULL COMMENT '데이터출처',
  created_at DATETIME NOT NULL COMMENT '등록일시',
  updated_at DATETIME NOT NULL COMMENT '수정일시',
  PRIMARY KEY (restaurant_id),
  CONSTRAINT fk_restaurants_district FOREIGN KEY (district_id) REFERENCES districts (district_id),
  CONSTRAINT fk_restaurants_category FOREIGN KEY (category_id) REFERENCES categories (category_id)
) COMMENT '음식점';

CREATE TABLE reviews (
  review_id BIGINT NOT NULL AUTO_INCREMENT COMMENT '후기ID',
  restaurant_id BIGINT NOT NULL COMMENT '음식점ID',
  user_id BIGINT NOT NULL COMMENT '회원ID',
  rating DECIMAL(2,1) NOT NULL COMMENT '종합별점',
  taste DECIMAL(2,1) NULL COMMENT '맛',
  service DECIMAL(2,1) NULL COMMENT '서비스',
  mood DECIMAL(2,1) NULL COMMENT '분위기',
  value_for_money DECIMAL(2,1) NULL COMMENT '가성비',
  content TEXT NOT NULL COMMENT '본문',
  visit_date DATE NOT NULL COMMENT '방문일',
  is_latest TINYINT(1) NOT NULL DEFAULT 1 COMMENT '최신후기여부',
  status VARCHAR(10) NOT NULL DEFAULT 'VISIBLE' COMMENT '상태',
  helpful_count INT NOT NULL DEFAULT 0 COMMENT '도움돼요수',
  applied_weight DECIMAL(4,3) NULL COMMENT '반영가중치',
  created_at DATETIME NOT NULL COMMENT '작성일시',
  updated_at DATETIME NOT NULL COMMENT '수정일시',
  PRIMARY KEY (review_id),
  CONSTRAINT fk_reviews_restaurant FOREIGN KEY (restaurant_id) REFERENCES restaurants (restaurant_id),
  CONSTRAINT fk_reviews_user FOREIGN KEY (user_id) REFERENCES users (user_id)
) COMMENT '후기';

CREATE TABLE review_images (
  image_id BIGINT NOT NULL AUTO_INCREMENT COMMENT '사진ID',
  review_id BIGINT NOT NULL COMMENT '후기ID',
  url VARCHAR(300) NOT NULL COMMENT '사진URL',
  sort_order TINYINT NOT NULL DEFAULT 0 COMMENT '순서',
  created_at DATETIME NOT NULL COMMENT '등록일시',
  PRIMARY KEY (image_id),
  CONSTRAINT fk_review_images_review FOREIGN KEY (review_id) REFERENCES reviews (review_id)
) COMMENT '후기사진';

CREATE TABLE restaurant_rating_stats (
  restaurant_id BIGINT NOT NULL COMMENT '음식점ID',
  weighted_score DECIMAL(3,2) NULL COMMENT '가중평점',
  simple_avg DECIMAL(3,2) NULL COMMENT '단순평균',
  review_count INT NOT NULL DEFAULT 0 COMMENT '후기수',
  weight_sum DECIMAL(8,3) NOT NULL DEFAULT 0 COMMENT '가중치합',
  taste_avg DECIMAL(3,2) NULL COMMENT '맛평균',
  service_avg DECIMAL(3,2) NULL COMMENT '서비스평균',
  mood_avg DECIMAL(3,2) NULL COMMENT '분위기평균',
  value_avg DECIMAL(3,2) NULL COMMENT '가성비평균',
  rating_hist VARCHAR(200) NULL COMMENT '별점분포JSON',
  calculated_at DATETIME NOT NULL COMMENT '계산일시',
  PRIMARY KEY (restaurant_id),
  CONSTRAINT fk_rating_stats_restaurant FOREIGN KEY (restaurant_id) REFERENCES restaurants (restaurant_id)
) COMMENT '음식점점수';

CREATE TABLE user_trust (
  user_id BIGINT NOT NULL COMMENT '회원ID',
  trust_score DECIMAL(5,2) NOT NULL DEFAULT 0 COMMENT '신뢰도',
  trust_level TINYINT NOT NULL DEFAULT 1 COMMENT '신뢰등급',
  review_count INT NOT NULL DEFAULT 0 COMMENT '후기수',
  helpful_weight DECIMAL(8,2) NOT NULL DEFAULT 0 COMMENT '받은공감가중합',
  avg_content_length INT NOT NULL DEFAULT 0 COMMENT '평균본문길이',
  photo_ratio DECIMAL(4,3) NOT NULL DEFAULT 0 COMMENT '사진비율',
  rating_stddev DECIMAL(4,3) NOT NULL DEFAULT 0 COMMENT '별점표준편차',
  extreme_ratio DECIMAL(4,3) NOT NULL DEFAULT 0 COMMENT '극단별점비율',
  hidden_review_count INT NOT NULL DEFAULT 0 COMMENT '숨김후기수',
  calculated_at DATETIME NOT NULL COMMENT '계산일시',
  PRIMARY KEY (user_id),
  CONSTRAINT fk_user_trust_user FOREIGN KEY (user_id) REFERENCES users (user_id)
) COMMENT '회원신뢰도';

CREATE TABLE review_helpfuls (
  review_id BIGINT NOT NULL COMMENT '후기ID',
  user_id BIGINT NOT NULL COMMENT '누른회원ID',
  created_at DATETIME NOT NULL COMMENT '누른일시',
  PRIMARY KEY (review_id, user_id),
  CONSTRAINT fk_helpfuls_review FOREIGN KEY (review_id) REFERENCES reviews (review_id),
  CONSTRAINT fk_helpfuls_user FOREIGN KEY (user_id) REFERENCES users (user_id)
) COMMENT '도움돼요';

CREATE TABLE review_reports (
  report_id BIGINT NOT NULL AUTO_INCREMENT COMMENT '신고ID',
  review_id BIGINT NOT NULL COMMENT '후기ID',
  reporter_id BIGINT NOT NULL COMMENT '신고자ID',
  reason VARCHAR(20) NOT NULL COMMENT '사유',
  detail VARCHAR(300) NULL COMMENT '상세',
  status VARCHAR(10) NOT NULL DEFAULT 'PENDING' COMMENT '처리상태',
  created_at DATETIME NOT NULL COMMENT '신고일시',
  PRIMARY KEY (report_id),
  UNIQUE KEY uk_reports_review_reporter (review_id, reporter_id),
  CONSTRAINT fk_reports_review FOREIGN KEY (review_id) REFERENCES reviews (review_id),
  CONSTRAINT fk_reports_reporter FOREIGN KEY (reporter_id) REFERENCES users (user_id)
) COMMENT '신고';

CREATE TABLE favorites (
  user_id BIGINT NOT NULL COMMENT '회원ID',
  restaurant_id BIGINT NOT NULL COMMENT '음식점ID',
  created_at DATETIME NOT NULL COMMENT '찜일시',
  PRIMARY KEY (user_id, restaurant_id),
  CONSTRAINT fk_favorites_user FOREIGN KEY (user_id) REFERENCES users (user_id),
  CONSTRAINT fk_favorites_restaurant FOREIGN KEY (restaurant_id) REFERENCES restaurants (restaurant_id)
) COMMENT '찜';

CREATE TABLE restaurant_ai_summaries (
  restaurant_id BIGINT NOT NULL COMMENT '음식점ID',
  one_line VARCHAR(200) NOT NULL COMMENT '한줄요약',
  pros TEXT NULL COMMENT '좋은점JSON',
  cons TEXT NULL COMMENT '아쉬운점JSON',
  menus TEXT NULL COMMENT '언급메뉴JSON',
  keywords TEXT NULL COMMENT '키워드JSON',
  based_review_count INT NOT NULL COMMENT '기준후기수',
  last_review_id BIGINT NULL COMMENT '마지막반영후기ID',
  model VARCHAR(50) NOT NULL COMMENT '모델',
  generated_at DATETIME NOT NULL COMMENT '생성일시',
  PRIMARY KEY (restaurant_id),
  CONSTRAINT fk_ai_summaries_restaurant FOREIGN KEY (restaurant_id) REFERENCES restaurants (restaurant_id)
) COMMENT 'AI후기요약';

CREATE TABLE rag_documents (
  doc_id BIGINT NOT NULL AUTO_INCREMENT COMMENT '문서ID',
  source_type VARCHAR(20) NOT NULL COMMENT '문서종류',
  source_id BIGINT NOT NULL COMMENT '원본ID',
  restaurant_id BIGINT NOT NULL COMMENT '음식점ID',
  content TEXT NOT NULL COMMENT '문서내용',
  embedding MEDIUMTEXT NULL COMMENT '임베딩JSON',
  updated_at DATETIME NOT NULL COMMENT '갱신일시',
  PRIMARY KEY (doc_id),
  CONSTRAINT fk_rag_documents_restaurant FOREIGN KEY (restaurant_id) REFERENCES restaurants (restaurant_id)
) COMMENT 'RAG문서';

CREATE TABLE chat_sessions (
  session_id VARCHAR(36) NOT NULL COMMENT '대화방ID',
  user_id BIGINT NULL COMMENT '회원ID',
  created_at DATETIME NOT NULL COMMENT '생성일시',
  PRIMARY KEY (session_id),
  CONSTRAINT fk_chat_sessions_user FOREIGN KEY (user_id) REFERENCES users (user_id)
) COMMENT '챗봇대화방';

CREATE TABLE chat_messages (
  message_id BIGINT NOT NULL AUTO_INCREMENT COMMENT '메시지ID',
  session_id VARCHAR(36) NOT NULL COMMENT '대화방ID',
  role VARCHAR(10) NOT NULL COMMENT '발화자',
  content TEXT NOT NULL COMMENT '내용',
  cited_restaurant_ids VARCHAR(200) NULL COMMENT '추천음식점ID목록',
  created_at DATETIME NOT NULL COMMENT '작성일시',
  PRIMARY KEY (message_id),
  CONSTRAINT fk_chat_messages_session FOREIGN KEY (session_id) REFERENCES chat_sessions (session_id)
) COMMENT '챗봇메시지';

-- ===== 인덱스 (명세서 3-3) : 목록·후기·점수 계산이 자주 쓰는 조건 =====
CREATE INDEX idx_restaurants_filter ON restaurants (status, district_id, category_id);
CREATE INDEX idx_restaurants_geo ON restaurants (lat, lng);
CREATE INDEX idx_restaurants_name ON restaurants (name);
CREATE INDEX idx_reviews_restaurant ON reviews (restaurant_id, status, is_latest);
CREATE INDEX idx_reviews_user ON reviews (user_id, created_at);
CREATE INDEX idx_rag_restaurant ON rag_documents (restaurant_id);
CREATE INDEX idx_chat_messages_session ON chat_messages (session_id, created_at);
