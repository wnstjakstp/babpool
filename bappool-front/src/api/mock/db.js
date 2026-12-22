// 백엔드 없이 화면을 만들 때 쓰는 가짜 데이터. 실제 data.sql과 같은 구 ID·카테고리 ID를 쓴다.
// 실제 서버로 바꾸려면 .env.local 에서 VITE_USE_MOCK=false

function rng(seed) {
  let s = seed >>> 0
  return () => ((s = (s * 1664525 + 1013904223) >>> 0) / 4294967296)
}

export const districts = [
  [1, '강남구', 37.5172, 127.0473], [2, '강동구', 37.5301, 127.1238], [3, '강북구', 37.6396, 127.0257],
  [4, '강서구', 37.5509, 126.8495], [5, '관악구', 37.4784, 126.9516], [6, '광진구', 37.5385, 127.0823],
  [7, '구로구', 37.4954, 126.8874], [8, '금천구', 37.4569, 126.8955], [9, '노원구', 37.6542, 127.0568],
  [10, '도봉구', 37.6688, 127.0471], [11, '동대문구', 37.5744, 127.0396], [12, '동작구', 37.5124, 126.9393],
  [13, '마포구', 37.5663, 126.9019], [14, '서대문구', 37.5791, 126.9368], [15, '서초구', 37.4837, 127.0324],
  [16, '성동구', 37.5633, 127.0371], [17, '성북구', 37.5894, 127.0167], [18, '송파구', 37.5145, 127.1059],
  [19, '양천구', 37.517, 126.8664], [20, '영등포구', 37.5264, 126.8962], [21, '용산구', 37.5324, 126.99],
  [22, '은평구', 37.6027, 126.9291], [23, '종로구', 37.5735, 126.979], [24, '중구', 37.5641, 126.9979],
  [25, '중랑구', 37.6063, 127.0925],
].map(([districtId, name, centerLat, centerLng]) => ({ districtId, city: '서울특별시', name, centerLat, centerLng }))

export const categories = ['한식', '일식', '중식', '양식', '아시안', '분식', '카페', '술집', '기타']
  .map((name, i) => ({ categoryId: i + 1, name, sortOrder: i + 1 }))

const NAMES = {
  1: ['국밥 한그릇', '할매 칼국수', '솥밥 정식', '돼지갈비 명가', '청국장 마을', '보쌈 하우스'],
  2: ['스시 하루', '을지 돈카츠', '텐동 하나', '규동 키친', '라멘 야타이', '우동 장인'],
  3: ['탕수육 1번지', '마라 공방', '짬뽕 대가', '딤섬 하우스'],
  4: ['파스타 하우스', '버거 스탠드', '스테이크 그릴', '비스트로 온'],
  5: ['쌀국수 포', '반미 스탠드', '팟타이 키친', '커리 하우스'],
  6: ['김밥 천국길', '떡볶이 연구소', '어묵 바'],
  7: ['로스터리 온', '브런치 랩', '디저트 공방'],
  8: ['하이볼 바', '이자카야 츠키', '타파스 바'],
  9: ['비건 테이블', '샐러드 데이'],
}
const COMMENTS = [
  '튀김이 바삭하고 기름지지 않아요.', '1인석이 있어 혼밥하기 좋아요.', '양이 넉넉하고 가격이 착해요.',
  '점심 피크엔 20분 정도 기다렸어요.', '직원분들이 친절하고 응대가 빨라요.', '국물이 진하고 깊어요.',
  '분위기가 좋아서 데이트로 추천해요.', '재료가 신선한 게 느껴져요.', '조금 짜지만 재방문 의사 있어요.',
  '주차가 어려운 편이에요.', '디저트까지 완벽했어요.', '가성비는 아쉬웠어요.',
]
// 한 사람은 어디서나 같은 등급이다: [닉네임, 신뢰도 등급]
const NICKS = [['맛탐정', 5], ['미식일기', 5], ['점심요정', 4], ['국밥러버', 4], ['혼밥장인', 5], ['먹깨비', 3], ['빵순이', 3], ['라멘덕후', 4],
  ['퇴근길한잔', 3], ['면요정', 4], ['주말브런치', 2], ['만두덕후', 4], ['골목탐험가', 5], ['냉면장인', 3], ['카페순례', 2], ['동네한바퀴', 3],
  ['야식대장', 2], ['점심고민중', 3], ['반찬투정', 2], ['새내기01', 1], ['새내기02', 1], ['새내기07', 1], ['오늘뭐먹지', 4], ['단골손님', 3]]
const star = (v) => Math.min(5, Math.max(1, Math.round(v * 2) / 2))
const avg = (v) => +Math.min(5, Math.max(1, v)).toFixed(1)

const badgeOf = (s, w) => (w < 3 ? null : s >= 4 ? 'HONOR' : s >= 3.5 ? 'RECOMMENDED' : s >= 3 ? 'NORMAL' : 'BELOW')

function makeRestaurants() {
  const r = rng(42)
  const list = []
  let id = 1
  for (const d of districts) {
    const n = d.districtId === 1 ? 38 : d.districtId === 15 ? 21 : 8 + Math.floor(r() * 8)
    for (let i = 0; i < n; i++) {
      const categoryId = 1 + Math.floor(r() * 9)
      const pool = NAMES[categoryId]
      const name = `${pool[Math.floor(r() * pool.length)]} ${d.name.replace('구', '')}${i > 5 ? ' ' + (i + 1) + '호점' : '점'}`
      const reviewCount = Math.floor(r() * 60)
      const weightSum = +(reviewCount * (0.5 + r() * 0.8)).toFixed(2)
      const weighted = +(2.6 + r() * 1.75).toFixed(2)
      const simple = +Math.min(5, weighted + (r() - 0.35) * 0.9).toFixed(2)
      const badge = badgeOf(weighted, weightSum)
      list.push({
        restaurantId: id, name, districtId: d.districtId, districtName: d.name, categoryId,
        categoryName: categories[categoryId - 1].name, priceLevel: 1 + Math.floor(r() * 3),
        thumbnailUrl: null,
        lat: +(d.centerLat + (r() - 0.5) * 0.028).toFixed(7), lng: +(d.centerLng + (r() - 0.5) * 0.036).toFixed(7),
        roadAddress: `서울 ${d.name} ${['테헤란로', '강남대로', '도산대로', '먹자골목길', '시장로'][Math.floor(r() * 5)]} ${10 + Math.floor(r() * 180)}`,
        phone: `02-${100 + Math.floor(r() * 899)}-${1000 + Math.floor(r() * 8999)}`,
        openingHours: ['11:00~21:00', '11:30~22:00 · 브레이크 15~17시', '08:00~22:00', '17:00~01:00'][Math.floor(r() * 4)],
        status: 'OPEN',
        weightedScore: reviewCount ? weighted : null, simpleAvg: reviewCount ? simple : null,
        reviewCount, weightSum, badge, collecting: !badge,
        
      })
      id++
    }
  }
  // 시연용 대표 가게
  Object.assign(list[0], { name: '스시 하루 강남', categoryId: 2, categoryName: '일식', priceLevel: 3, weightedScore: 4.21, simpleAvg: 4.38, reviewCount: 64, weightSum: 41.2, badge: 'HONOR', collecting: false, lat: 37.4986, lng: 127.0283 })
  Object.assign(list[1], { name: '을지 돈카츠 역삼점', categoryId: 2, categoryName: '일식', priceLevel: 2, weightedScore: 4.05, simpleAvg: 4.21, reviewCount: 41, weightSum: 28.4, badge: 'HONOR', collecting: false, lat: 37.5007, lng: 127.0365 })
  Object.assign(list[2], { name: '밥풀식당 강남점', categoryId: 1, categoryName: '한식', priceLevel: 2, weightedScore: 3.82, simpleAvg: 4.67, reviewCount: 27, weightSum: 12.9, badge: 'RECOMMENDED', collecting: false, lat: 37.5038, lng: 127.0249 })
  // 항목별 평균은 단순 평균 근처 값으로, 1~5점 안에서
  for (const x of list) {
    const s = x.simpleAvg
    Object.assign(x, s == null ? { tasteAvg: null, serviceAvg: null, moodAvg: null, valueAvg: null } : { tasteAvg: avg(s + 0.2), serviceAvg: avg(s - 0.1), moodAvg: avg(s - 0.2), valueAvg: avg(s - 0.3) })
  }
  return list
}
export const restaurants = makeRestaurants()

const reviewCache = new Map()
let reviewSeq = 100000
export function reviewsOf(restaurantId) {
  if (reviewCache.has(restaurantId)) return reviewCache.get(restaurantId)
  const rest = restaurants.find((x) => x.restaurantId === restaurantId)
  const r = rng(restaurantId * 7 + 3)
  const n = Math.min(rest?.reviewCount ?? 0, 24)
  const list = []
  const from = Math.floor(r() * NICKS.length)
  for (let i = 0; i < n; i++) {
    const [nickname, lv] = NICKS[(from + i) % NICKS.length]
    const rating = star((lv >= 3 ? rest.weightedScore : rest.simpleAvg) + (r() - 0.5) * 1.6)
    const c1 = Math.floor(r() * COMMENTS.length), c2 = (c1 + 1 + Math.floor(r() * (COMMENTS.length - 1))) % COMMENTS.length
    const text = `${COMMENTS[c1]} ${COMMENTS[c2]}`
    const month = 10 + Math.floor(r() * 3), day = 1 + Math.floor(r() * (month === 12 ? 20 : 27)) // 발표일(12/24)보다 미래 날짜가 나오지 않게
    const visitDate = `2026-${month}-${String(day).padStart(2, '0')}`
    list.push({
      reviewId: restaurantId * 1000 + i, restaurantId, restaurantName: rest.name, userId: 10 + Math.floor(r() * 40),
      nickname, trustLevel: lv, rating,
      taste: rating, service: Math.max(1, rating - 0.5), mood: null, valueForMoney: rating,
      content: text, visitDate,
      helpfulCount: Math.floor(r() * 20), appliedWeight: +((0.2 + 1.8 * (lv * 18) / 100)).toFixed(3),
      createdAt: `${visitDate}T19:20:00`, imageUrls: [], helpedByMe: false,
    })
  }
  reviewCache.set(restaurantId, list)
  return list
}
export const nextReviewId = () => ++reviewSeq

export const users = [
  { userId: 2, email: 'junseo@bappool.com', password: 'pool1234', nickname: '준서', role: 'USER', profileImageUrl: null, trustScore: 72.4, trustLevel: 4, reviewCount: 18 },
  { userId: 3, email: 'minseo@bappool.com', password: 'pool1234', nickname: '민서', role: 'USER', profileImageUrl: null, trustScore: 65.1, trustLevel: 4, reviewCount: 12 },
  { userId: 1, email: 'admin@bappool.com', password: 'pool1234', nickname: '운영자', role: 'ADMIN', profileImageUrl: null, trustScore: 50, trustLevel: 3, reviewCount: 0 },
]
export const favorites = new Map() // userId -> Set(restaurantId)
