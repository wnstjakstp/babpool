// 가짜 REST 서버. axios adapter 자리에 끼워서, 실제 스프링 API와 같은 주소·같은 응답 모양을 흉내 낸다.
// 그래서 VITE_USE_MOCK=false 로 바꾸면 화면 코드를 하나도 안 고치고 실제 서버에 붙는다.
import { districts, categories, restaurants, reviewsOf, nextReviewId, users, favorites } from './db'

const SESSION_KEY = 'bappool-mock-session'
const sleep = (ms) => new Promise((r) => setTimeout(r, ms))
const me = () => users.find((u) => u.userId === Number(localStorage.getItem(SESSION_KEY))) || null
const publicUser = (u) => { const { password, ...rest } = u; return rest }
const card = (r) => {
  const { roadAddress, phone, openingHours, status, tasteAvg, serviceAvg, moodAvg, valueAvg, ...c } = r
  return { ...c, favorite: !!(me() && favorites.get(me().userId)?.has(r.restaurantId)) }
}
const page = (arr, p = 0, size = 20) => ({
  content: arr.slice(p * size, p * size + size), page: +p, size: +size,
  totalElements: arr.length, totalPages: Math.max(1, Math.ceil(arr.length / size)),
})
class HttpError { constructor(status, code, message, fieldErrors) { Object.assign(this, { status, body: { code, message, fieldErrors } }) } }
const need = () => { if (!me()) throw new HttpError(401, 'UNAUTHORIZED', '로그인이 필요해요') }
const sorters = {
  score: (a, b) => (b.weightedScore ?? 0) - (a.weightedScore ?? 0),
  reviews: (a, b) => b.reviewCount - a.reviewCount,
  latest: (a, b) => b.restaurantId - a.restaurantId,
}
const dist = (a, b, c, d) => {
  const R = 6371000, t = Math.PI / 180
  const x = Math.sin(((c - a) * t) / 2) ** 2 + Math.cos(a * t) * Math.cos(c * t) * Math.sin(((d - b) * t) / 2) ** 2
  return 2 * R * Math.asin(Math.sqrt(x))
}

const routes = [
  // ---- 회원 ----
  ['post', /^\/users$/, ({ body }) => {
    if (users.some((u) => u.email === body.email)) throw new HttpError(409, 'DUPLICATE_EMAIL', '이미 가입된 이메일이에요')
    if (users.some((u) => u.nickname === body.nickname)) throw new HttpError(409, 'DUPLICATE_NICKNAME', '이미 사용 중인 닉네임이에요')
    const u = { userId: users.length + 10, ...body, role: 'USER', profileImageUrl: null, trustScore: 14, trustLevel: 1, reviewCount: 0 }
    users.push(u); localStorage.setItem(SESSION_KEY, u.userId); return publicUser(u)
  }],
  ['post', /^\/auth\/login$/, ({ body }) => {
    const u = users.find((x) => x.email === body.email && x.password === body.password)
    if (!u) throw new HttpError(401, 'INVALID_CREDENTIALS', '이메일 또는 비밀번호가 맞지 않아요')
    localStorage.setItem(SESSION_KEY, u.userId); return publicUser(u)
  }],
  ['post', /^\/auth\/logout$/, () => { localStorage.removeItem(SESSION_KEY); return {} }],
  ['get', /^\/auth\/me$/, () => { need(); return publicUser(me()) }],
  ['patch', /^\/users\/me$/, ({ body }) => { need(); Object.assign(me(), body); return publicUser(me()) }],
  ['get', /^\/users\/me\/trust$/, () => {
    need(); const u = me()
    return { userId: u.userId, trustScore: u.trustScore, trustLevel: u.trustLevel, reviewCount: u.reviewCount, helpfulWeight: 23.5, avgContentLength: 210, photoRatio: 0.444, ratingStddev: 0.62, extremeRatio: 0.11, hiddenReviewCount: 0,
      factors: { activity: 0.75, helpful: 0.7, quality: 0.57, tenure: 1, distribution: 0.78, penalty: 0 } }
  }],
  ['get', /^\/users\/me\/favorites$/, () => { need(); const s = favorites.get(me().userId) || new Set(); return restaurants.filter((r) => s.has(r.restaurantId)).map(card) }],
  ['get', /^\/users\/(\d+)\/reviews$/, ({ m, params }) => {
    const mine = restaurants.slice(0, 6).map((r, i) => ({ ...reviewsOf(r.restaurantId)[0], userId: +m[1], nickname: me()?.nickname || '준서', trustLevel: 4, restaurantName: r.name, reviewId: 900 + i }))
    return page(mine.filter((x) => x.restaurantId), params.page, params.size)
  }],
  // ---- 기준 정보 ----
  ['get', /^\/districts$/, () => districts.map((d) => ({ ...d, restaurantCount: restaurants.filter((r) => r.districtId === d.districtId).length }))],
  ['get', /^\/categories$/, () => categories],
  // ---- 음식점 ----
  ['get', /^\/restaurants\/in-bounds$/, ({ params: p }) => restaurants
    .filter((r) => r.lat >= p.swLat && r.lat <= p.neLat && r.lng >= p.swLng && r.lng <= p.neLng && (!p.categoryId || r.categoryId == p.categoryId))
    .sort(sorters.score).slice(0, 200).map(card)],
  ['get', /^\/restaurants\/nearby$/, ({ params: p }) => restaurants
    .map((r) => ({ ...card(r), distanceM: Math.round(dist(+p.lat, +p.lng, r.lat, r.lng)) }))
    .filter((r) => r.distanceM <= (+p.radius || 1000)).sort(p.sort === 'distance' ? (a, b) => a.distanceM - b.distanceM : sorters.score)],
  ['get', /^\/restaurants$/, ({ params: p }) => {
    let list = restaurants.filter((r) =>
      (!p.districtId || r.districtId == p.districtId) && (!p.categoryId || r.categoryId == p.categoryId) &&
      (!p.priceLevel || r.priceLevel == p.priceLevel) && (!p.badge || r.badge === p.badge) &&
      (!p.q || String(p.q).split(/\s+/).every((k) => (r.name + r.districtName + r.categoryName).includes(k))))
    list = [...list].sort(sorters[p.sort] || sorters.score)
    return page(list.map(card), p.page, p.size)
  }],
  ['get', /^\/restaurants\/(\d+)$/, ({ m }) => {
    const r = restaurants.find((x) => x.restaurantId === +m[1]); if (!r) throw new HttpError(404, 'NOT_FOUND', '찾을 수 없어요')
    // 가짜 후기는 24개까지만 만들어 두므로, 그 비율을 전체 후기 수에 맞춰 늘린다 (합계 = reviewCount)
    const hist = { 1: 0, 2: 0, 3: 0, 4: 0, 5: 0 }; const all = reviewsOf(r.restaurantId)
    for (let i = 0; i < r.reviewCount; i++) hist[Math.round(all[i % all.length].rating)]++
    return { ...card(r), roadAddress: r.roadAddress, phone: r.phone, openingHours: r.openingHours, status: r.status,
      tasteAvg: r.tasteAvg, serviceAvg: r.serviceAvg, moodAvg: r.moodAvg, valueAvg: r.valueAvg, ratingHist: JSON.stringify(hist) }
  }],
  ['get', /^\/restaurants\/(\d+)\/rating$/, ({ m }) => {
    const r = restaurants.find((x) => x.restaurantId === +m[1])
    const top = [...reviewsOf(r.restaurantId)].sort((a, b) => b.appliedWeight - a.appliedWeight).slice(0, 5)
    return { restaurantId: r.restaurantId, weightedScore: r.weightedScore, simpleAvg: r.simpleAvg, reviewCount: r.reviewCount, weightSum: r.weightSum,
      badge: r.badge, collecting: r.collecting, priorMean: 3.0, priorWeight: 5.0,
      topReviews: top.map((v) => ({ reviewId: v.reviewId, nickname: v.nickname, trustLevel: v.trustLevel, rating: v.rating, appliedWeight: v.appliedWeight, excerpt: v.content.slice(0, 40) })),
      formula: 'w = (0.2 + 1.8×T/100) × 최근성,  R = (Σw·별점 + C·m) ÷ (Σw + C)' }
  }],
  ['post', /^\/restaurants\/(\d+)\/favorite$/, ({ m }) => { need(); const s = favorites.get(me().userId) || new Set(); s.add(+m[1]); favorites.set(me().userId, s); return {} }],
  ['delete', /^\/restaurants\/(\d+)\/favorite$/, ({ m }) => { need(); favorites.get(me().userId)?.delete(+m[1]); return {} }],
  ['get', /^\/restaurants\/(\d+)\/summary$/, ({ m }) => {
    const r = restaurants.find((x) => x.restaurantId === +m[1])
    if (!r || r.reviewCount < 5) throw new HttpError(404, 'NO_SUMMARY', '후기가 5개 모이면 AI 요약이 생겨요')
    return { restaurantId: r.restaurantId, oneLine: r.restaurantId === 1 ? '숙성 회가 신선하고 오마카세 구성이 알차요. 저녁엔 예약 필수' : '재료가 신선하고 응대가 친절해요. 피크 시간엔 웨이팅이 있어요',
      pros: JSON.stringify(['재료가 신선함 (12명)', '친절한 응대 (8명)']), cons: JSON.stringify(['피크 시간 웨이팅 (6명)']),
      menus: JSON.stringify(['대표 메뉴', '세트']), keywords: JSON.stringify(['#혼밥', '#가성비', '#데이트']), basedReviewCount: Math.min(30, r.reviewCount), model: 'gpt-4.1-mini', generatedAt: '2026-12-22T04:00:12' }
  }],
  // ---- 후기 ----
  ['get', /^\/restaurants\/(\d+)\/reviews$/, ({ m, params: p }) => {
    const s = { trust: (a, b) => b.appliedWeight - a.appliedWeight, latest: (a, b) => b.createdAt.localeCompare(a.createdAt), rating: (a, b) => b.rating - a.rating }
    return page([...reviewsOf(+m[1])].sort(s[p.sort] || s.trust), p.page, p.size || 10)
  }],
  ['post', /^\/restaurants\/(\d+)\/reviews$/, ({ m, body }) => {
    need()
    if (!body.rating || !body.content || body.content.length < 20) throw new HttpError(400, 'VALIDATION_ERROR', '입력값을 확인해 주세요', { content: '20~1000자로 써 주세요' })
    const r = restaurants.find((x) => x.restaurantId === +m[1]); const u = me()
    const list = reviewsOf(r.restaurantId)
    const replaced = list.some((v) => v.userId === u.userId)
    list.unshift({ ...body, reviewId: nextReviewId(), restaurantId: r.restaurantId, restaurantName: r.name, userId: u.userId, nickname: u.nickname, trustLevel: u.trustLevel,
      helpfulCount: 0, appliedWeight: +(0.2 + 1.8 * u.trustScore / 100).toFixed(3), createdAt: new Date().toISOString(), imageUrls: body.imageUrls || [] })
    const w = 0.2 + 1.8 * u.trustScore / 100
    r.weightedScore = +(((r.weightedScore || 3) * (r.weightSum + 5) + w * body.rating) / (r.weightSum + 5 + w)).toFixed(2)
    r.weightSum = +(r.weightSum + w).toFixed(2); r.reviewCount++
    return { reviewId: list[0].reviewId, replacedPrevious: replaced, newWeightedScore: r.weightedScore }
  }],
  ['get', /^\/reviews\/(\d+)$/, ({ m }) => {
    for (const r of restaurants.slice(0, 60)) { const v = reviewsOf(r.restaurantId).find((x) => x.reviewId === +m[1]); if (v) return v }
    throw new HttpError(404, 'NOT_FOUND', '찾을 수 없어요')
  }],
  ['put', /^\/reviews\/(\d+)$/, ({ m, body }) => {
    need()
    for (const r of restaurants) { const v = reviewsOf(r.restaurantId).find((x) => x.reviewId === +m[1]); if (v) return Object.assign(v, body) }
    throw new HttpError(404, 'NOT_FOUND', '찾을 수 없어요')
  }],
  ['delete', /^\/reviews\/(\d+)$/, ({ m }) => {
    need()
    for (const r of restaurants) {
      const list = reviewsOf(r.restaurantId); const i = list.findIndex((x) => x.reviewId === +m[1])
      if (i < 0) continue
      const w = list[i].appliedWeight, sum = r.weightSum + 5
      r.weightedScore = +((r.weightedScore * sum - w * list[i].rating) / (sum - w)).toFixed(2)
      r.weightSum = +(r.weightSum - w).toFixed(2); r.reviewCount--; list.splice(i, 1)
      return {}
    }
    throw new HttpError(404, 'NOT_FOUND', '찾을 수 없어요')
  }],
  ['post', /^\/reviews\/(\d+)\/helpful$/, () => { need(); return {} }],
  ['delete', /^\/reviews\/(\d+)\/helpful$/, () => { need(); return {} }],
  ['post', /^\/reviews\/(\d+)\/reports$/, () => { need(); return {} }],
  // ---- 업로드 ----
  ['post', /^\/uploads$/, ({ rawData }) => { need(); const f = rawData?.get?.('file'); return { url: f ? URL.createObjectURL(f) : '' } }],
  // ---- AI 챗봇 ----
  ['post', /^\/chat$/, ({ body }) => {
    const q = body.message || ''
    const d = districts.find((x) => q.includes(x.name.replace('구', ''))) || districts[0]
    const c = categories.find((x) => q.includes(x.name))
    const maxPrice = /가성비|저렴|싼/.test(q) ? 2 : null
    const picks = restaurants.filter((r) => r.districtId === d.districtId && (!c || r.categoryId === c.categoryId) && (!maxPrice || r.priceLevel <= maxPrice) && !r.collecting).sort(sorters.score).slice(0, 3)
    return { sessionId: body.sessionId || crypto.randomUUID(),
      conditions: { district: d.name, category: c?.name || '', maxPrice: maxPrice || '' },
      answer: `${d.name}${c ? ' · ' + c.name : ''} 조건으로 ${picks.length}곳을 골랐어요. 점수와 가격은 밥풀 DB 값 그대로예요.`,
      recommendations: picks.map((r, i) => ({ ...card(r), reason: ['신뢰 리뷰어 평가가 가장 높아요', '혼밥하기 좋고 회전이 빨라요', '가격 대비 만족도가 높아요'][i] })) }
  }],
]

export async function mockAdapter(config) {
  await sleep(180 + Math.random() * 220) // 실제 네트워크처럼 약간 기다림
  const method = (config.method || 'get').toLowerCase()
  const url = (config.url || '').replace(/^\/api/, '').split('?')[0]
  const params = config.params || {}
  let body = {}
  if (typeof config.data === 'string') { try { body = JSON.parse(config.data) } catch {} }
  const ok = (data, status = 200) => ({ data, status, statusText: 'OK', headers: {}, config, request: {} })
  for (const [mth, re, fn] of routes) {
    const m = url.match(re)
    if (m && mth === method) {
      try {
        return ok(fn({ m, params, body, rawData: config.data }), method === 'post' ? 201 : 200)
      } catch (e) {
        if (e instanceof HttpError) return Promise.reject({ response: { status: e.status, data: e.body }, config })
        throw e
      }
    }
  }
  return Promise.reject({ response: { status: 501, data: { code: 'NOT_IMPLEMENTED', message: `mock에 없는 API: ${method.toUpperCase()} ${url}` } }, config })
}
