// 배지 기준: 명예 4.00↑ · 추천 3.50↑ · 보통 3.00↑ · 아쉬움 3.00↓ · Σw < 3 이면 평가 수집 중
export const BADGE = {
  HONOR: { label: 'POOL 명예', cls: 'honor' },
  RECOMMENDED: { label: '추천', cls: 'rec' },
  NORMAL: { label: '보통', cls: 'normal' },
  BELOW: { label: '아쉬움', cls: 'below' },
  COLLECTING: { label: '평가 수집 중', cls: 'collecting' },
}
export const gradeOf = (r) => (r?.collecting ? 'COLLECTING' : r?.badge || 'COLLECTING')
export const scoreText = (r) => (r?.collecting || r?.weightedScore == null ? '수집 중' : Number(r.weightedScore).toFixed(2))
// ₩ 기호를 반복하면 취소선처럼 보여서 글자로 쓴다
export const PRICE = { 1: '1만원 이하', 2: '1~2만원', 3: '2~4만원', 4: '4만원 이상' }
export const price = (n) => PRICE[n] || '가격 정보 없음'
// 챗봇 조건 maxPrice: "이 가격 단계 이하"로 찾는다. 4는 모든 가격이 포함된다
export const PRICE_MAX = { 1: '1만원 이하', 2: '2만원 이하', 3: '4만원 이하', 4: '가격 제한 없음' }
export const LEVEL = { 1: '새싹', 2: '밥알', 3: '한 공기', 4: '미식가', 5: '밥풀 마스터' }
export const parseJsonList = (v) => {
  if (Array.isArray(v)) return v
  try { return JSON.parse(v || '[]') } catch { return [] }
}
