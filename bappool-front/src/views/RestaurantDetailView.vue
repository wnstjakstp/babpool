<script setup>
// 05 음식점 상세 — S02 상세 · R01 후기 · AI01 요약 · 06 왜 이 점수(S03 모달)
import { ref, computed, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import Icon from '@/components/Icon.vue'
import Thumb from '@/components/Thumb.vue'
import ScoreLine from '@/components/ScoreLine.vue'
import ReviewItem from '@/components/ReviewItem.vue'
import KakaoMap from '@/components/KakaoMap.vue'
import RatingBasisModal from '@/components/RatingBasisModal.vue'
import ReportModal from '@/components/ReportModal.vue'
import BaseModal from '@/components/BaseModal.vue'
import EmptyState from '@/components/EmptyState.vue'
import { restaurantApi, reviewApi } from '@/api'
import { gradeOf, price, parseJsonList } from '@/utils/score'
import { useAuthStore } from '@/stores/auth'
import { useToast } from '@/stores/toast'

const route = useRoute(); const router = useRouter()
const auth = useAuthStore(); const toast = useToast()
const id = computed(() => Number(route.params.id))
const r = ref(null); const summary = ref(null); const summaryErr = ref(null)
const reviews = ref(null); const sort = ref('trust'); const page = ref(0)
const tab = ref('reviews'); const showBasis = ref(false)

const error = ref(null); const reviewError = ref(''); const moreBusy = ref(false)
const reporting = ref(null); const removing = ref(null); const busy = ref(false) // 신고·삭제 모달의 대상 후기

const hist = computed(() => {
  const h = parseHist(r.value?.ratingHist)
  const total = Object.values(h).reduce((a, b) => a + b, 0) || 1
  return [5, 4, 3, 2, 1].map((s) => ({ s, c: h[s] || 0, p: ((h[s] || 0) / total) * 100 }))
})
function parseHist(v) { try { return (typeof v === 'string' ? JSON.parse(v) : v) || {} } catch { return {} } }
// 맛·서비스·분위기·가성비 평균 (아무도 안 매겼으면 null)
const aspects = computed(() => [['맛', 'tasteAvg'], ['서비스', 'serviceAvg'], ['분위기', 'moodAvg'], ['가성비', 'valueAvg']]
  .map(([label, k]) => ({ label, v: r.value?.[k] == null ? null : Number(r.value[k]) })))
// 대표 사진 + 후기 사진으로 갤러리를 채운다. 없거나 깨진 사진은 빼고, 하나도 없으면 갤러리를 숨긴다
const brokenPhotos = ref(new Set())
const photos = computed(() => [...new Set([r.value?.thumbnailUrl, ...(reviews.value?.content || []).flatMap((v) => v.imageUrls || [])])]
  .filter((u) => u && !brokenPhotos.value.has(u)).slice(0, 5))
// 후기가 충분한데 요약이 없으면 아직 안 만든 것이다. "5개 모이면"이라는 서버 문구는 맞지 않아서 따로 쓴다
const noSummaryText = computed(() => (summaryErr.value?.code === 'NO_SUMMARY'
  ? ((r.value?.reviewCount ?? 0) >= 5 ? '아직 이 가게의 AI 요약이 없어요' : '후기가 5개 모이면 AI 요약이 생겨요')
  : 'AI 요약을 불러오지 못했어요'))

async function loadReviews(append = false) {
  const rid = id.value; reviewError.value = ''
  if (append) moreBusy.value = true
  const target = append ? page.value + 1 : 0
  try {
    const res = await reviewApi.list(rid, { sort: sort.value, page: target, size: 10 })
    if (rid !== id.value) return
    page.value = target
    reviews.value = append && reviews.value ? { ...res, content: [...reviews.value.content, ...res.content] } : res
  } catch (e) {
    if (append) toast.show(e.message || '후기를 더 불러오지 못했어요', 'error')
    else reviewError.value = e.message || '잠시 후 다시 시도해 주세요'
  } finally { moreBusy.value = false }
}
async function loadDetail() {
  const rid = id.value
  try { const d = await restaurantApi.detail(rid); if (rid === id.value) { r.value = d; if (route.name === 'detail') document.title = `${d.name} · 밥풀` } }
  catch (e) { if (rid === id.value) error.value = e }
}
async function load() {
  const rid = id.value
  r.value = null; reviews.value = null; summary.value = null; summaryErr.value = null; error.value = null; page.value = 0
  // 상세·후기·요약을 동시에 부른다. 하나가 실패해도 나머지는 보여준다.
  restaurantApi.summary(rid).then((s) => { if (rid === id.value) summary.value = s }).catch((e) => { if (rid === id.value) summaryErr.value = e })
  await Promise.all([loadDetail(), loadReviews()])
}
watch(sort, () => loadReviews())
watch(id, (v) => { if (v) load() })
onMounted(load)

const needLogin = () => { if (!auth.me) { router.push({ name: 'login', query: { redirect: route.fullPath } }); return true } return false }
async function toggleFav() {
  if (needLogin()) return
  try {
    r.value.favorite ? await restaurantApi.unfavorite(id.value) : await restaurantApi.favorite(id.value)
    r.value.favorite = !r.value.favorite; toast.show(r.value.favorite ? '찜했어요' : '찜을 취소했어요')
  } catch (e) { toast.show(e.message, 'error') }
}
const helping = new Set() // 응답이 오기 전에 또 눌러서 숫자가 두 번 바뀌는 것을 막는다
async function helpful(v) {
  if (needLogin() || helping.has(v.reviewId)) return
  const on = !v.helpedByMe // 필드가 없으면 false로 본다
  helping.add(v.reviewId)
  try {
    on ? await reviewApi.helpful(v.reviewId) : await reviewApi.unhelpful(v.reviewId)
    v.helpedByMe = on; v.helpfulCount = Math.max(0, (v.helpfulCount || 0) + (on ? 1 : -1))
  } catch (e) {
    if (e.code === 'ALREADY_HELPFUL') v.helpedByMe = true // 이미 눌러 둔 후기: 숫자는 그대로 두고 표시만 맞춘다
    toast.show(e.message, 'error')
  } finally { helping.delete(v.reviewId) }
}
function report(v) { if (!needLogin()) reporting.value = v }
async function sendReport(body) {
  busy.value = true
  try { await reviewApi.report(reporting.value.reviewId, body); reporting.value = null; toast.show('신고가 접수됐어요') }
  catch (e) { toast.show(e.message || '신고하지 못했어요', 'error') } finally { busy.value = false }
}
async function remove() {
  busy.value = true
  try {
    await reviewApi.remove(removing.value.reviewId); removing.value = null
    toast.show('후기를 삭제했어요'); await Promise.all([loadDetail(), loadReviews()])
  } catch (e) { toast.show(e.message || '삭제하지 못했어요', 'error') } finally { busy.value = false }
}
async function share() {
  try { await navigator.clipboard.writeText(location.href); toast.show('링크를 복사했어요') }
  catch { toast.show('링크를 복사하지 못했어요. 주소창에서 복사해 주세요', 'error') }
}
</script>

<template>
  <div v-if="r" class="page detail">
    <div class="main">
      <nav class="crumb" aria-label="현재 위치"><RouterLink to="/restaurants">음식점 목록</RouterLink><Icon name="chev" :size="14" />{{ r.districtName }}<Icon name="chev" :size="14" />{{ r.categoryName }}</nav>

      <div v-if="photos.length" class="gallery" :class="'n' + photos.length">
        <img v-for="(u, i) in photos" :key="u" :src="u" :alt="i === 0 ? `${r.name} 대표 사진` : `${r.name} 후기 사진 ${i}`" loading="lazy" @error="brokenPhotos = new Set([...brokenPhotos, u])" />
      </div>

      <header class="title">
        <Thumb v-if="!photos.length" :category="r.categoryName" :icon="32" class="th" />
        <div>
          <h1>{{ r.name }}</h1>
          <p class="muted">{{ r.districtName }} · {{ r.categoryName }} · {{ price(r.priceLevel) }}</p>
        </div>
      </header>

      <section class="card scorebox" aria-label="밥풀 점수">
        <div class="total">
          <h2 class="lbl">밥풀 점수</h2>
          <ScoreLine :r="r" large />
          <p class="basis">{{ gradeOf(r) === 'COLLECTING' ? '믿을 만한 후기가 더 모이면 점수가 나와요' : '리뷰어 신뢰도를 반영한 점수예요' }}</p>
          <button type="button" class="btn btn-line btn-sm why" @click="showBasis = true"><Icon name="shield" :size="16" />왜 이 점수일까요?</button>
        </div>
        <dl class="aspects">
          <div v-for="a in aspects" :key="a.label"><dt>{{ a.label }}</dt><dd class="track"><i :style="{ width: ((a.v || 0) / 5) * 100 + '%' }" /></dd><dd class="v num">{{ a.v == null ? '-' : a.v.toFixed(1) }}</dd></div>
        </dl>
      </section>

      <div class="tabs">
        <button type="button" :class="{ on: tab === 'reviews' }" :aria-pressed="tab === 'reviews'" @click="tab = 'reviews'">후기 {{ r.reviewCount }}</button>
        <button type="button" :class="{ on: tab === 'ai' }" :aria-pressed="tab === 'ai'" @click="tab = 'ai'">AI 요약</button>
        <button type="button" :class="{ on: tab === 'info' }" :aria-pressed="tab === 'info'" @click="tab = 'info'">정보</button>
      </div>

      <section v-if="tab !== 'info'" class="ai-card" aria-label="AI 후기 요약">
        <p class="ai-head"><Icon name="spark" :size="16" class="sp" /><b>AI 후기 요약</b><span v-if="summary">신뢰도 높은 후기 {{ summary.basedReviewCount }}개 기준</span></p>
        <template v-if="summary">
          <p class="one">{{ summary.oneLine }}</p>
          <div v-if="tab === 'ai'" class="pc">
            <div v-if="parseJsonList(summary.pros).length"><h3>좋은 점</h3><ul><li v-for="t in parseJsonList(summary.pros)" :key="t"><Icon name="plus" :size="16" class="good" />{{ t }}</li></ul></div>
            <div v-if="parseJsonList(summary.cons).length"><h3>아쉬운 점</h3><ul><li v-for="t in parseJsonList(summary.cons)" :key="t"><Icon name="minus" :size="16" class="bad" />{{ t }}</li></ul></div>
          </div>
          <p v-if="parseJsonList(summary.keywords).length" class="tags"><span v-for="k in parseJsonList(summary.keywords)" :key="k">{{ k }}</span></p>
        </template>
        <p v-else-if="summaryErr" class="none">{{ noSummaryText }}</p>
        <div v-else class="skeleton" style="height:24px;width:70%;margin-top:8px" />
      </section>

      <section v-if="tab === 'reviews'" aria-label="후기">
        <div v-if="r.reviewCount" class="review-head">
          <div class="seg"><button type="button" :class="{ on: sort === 'trust' }" :aria-pressed="sort === 'trust'" @click="sort = 'trust'">신뢰도순</button><button type="button" :class="{ on: sort === 'latest' }" :aria-pressed="sort === 'latest'" @click="sort = 'latest'">최신순</button><button type="button" :class="{ on: sort === 'rating' }" :aria-pressed="sort === 'rating'" @click="sort = 'rating'">별점순</button></div>
        </div>
        <EmptyState v-if="reviewError" icon="alert" title="후기를 불러오지 못했어요" :desc="reviewError"><button type="button" class="btn btn-gray btn-sm" @click="loadReviews()">다시 시도</button></EmptyState>
        <div v-else-if="!reviews" class="sk"><div v-for="i in 3" :key="i" class="skeleton" style="height:120px" /></div>
        <EmptyState v-else-if="!reviews.content.length" icon="edit" title="아직 후기가 없어요" desc="첫 후기를 남겨 주세요. 후기가 쌓이면 밥풀 점수가 생겨요.">
          <RouterLink :to="`/restaurants/${id}/review`" class="btn btn-primary btn-sm">후기 쓰기</RouterLink>
        </EmptyState>
        <template v-else>
          <ReviewItem v-for="v in reviews.content" :key="v.reviewId" :v="v" :mine="auth.me?.userId === v.userId"
                      @helpful="helpful" @report="report" @edit="router.push(`/reviews/${v.reviewId}/edit`)" @remove="removing = v" />
          <button v-if="page < reviews.totalPages - 1" type="button" class="btn btn-gray btn-block more" :disabled="moreBusy" @click="loadReviews(true)">{{ moreBusy ? '불러오는 중…' : '후기 더 보기' }}</button>
        </template>
      </section>

      <ul v-if="tab === 'info'" class="info-list">
        <li><Icon name="pin" :size="18" />{{ r.roadAddress || '주소 정보 없음' }}</li>
        <li><Icon name="clock" :size="18" />{{ r.openingHours || '영업시간 정보 없음' }}</li>
        <li><Icon name="phone" :size="18" />{{ r.phone || '전화번호 정보 없음' }}</li>
      </ul>
    </div>

    <aside class="side">
      <div class="acts">
        <RouterLink :to="`/restaurants/${id}/review`" class="btn btn-primary btn-lg write"><Icon name="edit" :size="18" />후기 쓰기</RouterLink>
        <button type="button" class="btn btn-line" :class="{ faved: r.favorite }" :aria-pressed="!!r.favorite" @click="toggleFav"><Icon name="heart" :size="18" />{{ r.favorite ? '찜한 가게' : '찜하기' }}</button>
        <button type="button" class="btn btn-line" @click="share"><Icon name="share" :size="18" />공유하기</button>
      </div>
      <div class="card mapcard">
        <div class="mini"><KakaoMap :restaurants="[r]" :center="{ lat: Number(r.lat), lng: Number(r.lng) }" :level="4" :interactive="false" /></div>
        <ul class="info-list small">
          <li><Icon name="pin" :size="18" />{{ r.roadAddress || '주소 정보 없음' }}</li>
          <li><Icon name="clock" :size="18" />{{ r.openingHours || '영업시간 정보 없음' }}</li>
          <li><Icon name="phone" :size="18" />{{ r.phone || '전화번호 정보 없음' }}</li>
        </ul>
      </div>
      <div v-if="r.reviewCount" class="card histcard">
        <h2 class="lbl">별점 분포</h2>
        <div v-for="h in hist" :key="h.s" class="hist"><span>{{ h.s }}점</span><span class="track"><i :style="{ width: h.p + '%' }" /></span><span class="c num">{{ h.c }}</span></div>
      </div>
    </aside>

    <RatingBasisModal v-if="showBasis" :restaurant-id="id" @close="showBasis = false" />
    <ReportModal v-if="reporting" :busy="busy" @close="reporting = null" @submit="sendReport" />
    <BaseModal v-if="removing" title="후기를 삭제할까요?" @close="removing = null">
      <p class="muted">삭제하면 되돌릴 수 없고, 밥풀 점수가 다시 계산돼요.</p>
      <div class="confirm"><button type="button" class="btn btn-gray" @click="removing = null">취소</button><button type="button" class="btn btn-danger" :disabled="busy" @click="remove">{{ busy ? '삭제 중…' : '삭제하기' }}</button></div>
    </BaseModal>
  </div>

  <div v-else-if="error" class="page">
    <EmptyState icon="alert" :title="error.status === 404 ? '찾을 수 없는 가게예요' : '가게 정보를 불러오지 못했어요'" :desc="error.status === 404 ? '문을 닫았거나 주소가 바뀌었을 수 있어요.' : error.message">
      <button v-if="error.status !== 404" type="button" class="btn btn-gray btn-sm" @click="load">다시 시도</button>
      <RouterLink to="/restaurants" class="btn btn-primary btn-sm">음식점 목록으로</RouterLink>
    </EmptyState>
  </div>

  <div v-else class="page detail" aria-busy="true" aria-label="가게 정보를 불러오는 중">
    <div class="sk"><div class="skeleton" style="height:20px;width:200px" /><div class="skeleton" style="height:280px" /><div class="skeleton" style="height:40px;width:50%" /><div class="skeleton" style="height:190px" /></div>
    <div class="sk"><div class="skeleton" style="height:108px" /><div class="skeleton" style="height:330px" /></div>
  </div>
</template>

<style scoped>
.detail { display: grid; grid-template-columns: minmax(0, 1fr) 360px; gap: var(--s-7); align-items: start; }
.crumb { display: flex; align-items: center; gap: var(--s-1); font-size: var(--fs-sub); color: var(--gray-600); }
.crumb a { padding: 2px 0; border-radius: var(--r-xs); }
.crumb a:hover { color: var(--ink); text-decoration: underline; text-underline-offset: 3px; }
.crumb svg { color: var(--gray-400); }

/* 사진 수(1~5)에 맞춰 칸을 나눈다 */
.gallery { display: grid; gap: var(--s-2); height: 300px; margin-top: var(--s-3); border-radius: var(--r-lg); overflow: hidden; }
.gallery img { width: 100%; height: 100%; min-height: 0; object-fit: cover; background: var(--gray-100); }
.n2 { grid-template-columns: 1fr 1fr; }
.n3 { grid-template: 1fr 1fr / 2fr 1fr; } .n3 img:first-child { grid-row: span 2; }
.n4 { grid-template: 1fr 1fr / 2fr 1fr 1fr; } .n4 img:first-child { grid-row: span 2; } .n4 img:nth-child(2) { grid-column: span 2; }
.n5 { grid-template: 1fr 1fr / 2fr 1fr 1fr; } .n5 img:first-child { grid-row: span 2; }

.title { display: flex; align-items: center; gap: var(--s-4); margin-top: var(--s-5); }
.th { width: 72px; height: 72px; }

.scorebox { display: grid; grid-template-columns: auto minmax(0, 1fr); gap: var(--s-7); align-items: center; margin-top: var(--s-5); padding: var(--s-5); }
.lbl { font-size: var(--fs-sub); font-weight: 700; color: var(--gray-700); letter-spacing: 0; }
.basis { font-size: var(--fs-sub); color: var(--gray-600); }
.why { margin-top: var(--s-3); }
.why svg { color: var(--brand); }
.aspects { margin: 0; padding-left: var(--s-7); border-left: 1px solid var(--gray-200); display: flex; flex-direction: column; gap: var(--s-3); }
.aspects > div { display: grid; grid-template-columns: 48px 1fr 28px; align-items: center; gap: var(--s-3); font-size: var(--fs-sub); }
.aspects dt { color: var(--gray-700); }
.aspects dd { margin: 0; }
.aspects .v { font-weight: 700; text-align: right; }

.tabs { display: flex; gap: var(--s-5); margin-top: var(--s-6); border-bottom: 1px solid var(--gray-200); }
.tabs button { height: 48px; margin-bottom: -1px; font-weight: 600; color: var(--gray-600); border-bottom: 2px solid transparent; transition: color var(--fast); }
.tabs button:hover { color: var(--ink); }
.tabs button.on { color: var(--ink); font-weight: 700; border-color: var(--brand-strong); }

.ai-card { margin-top: var(--s-4); padding: var(--s-4) var(--s-5); border-radius: var(--r-lg); background: var(--gray-50); }
.ai-head { display: flex; align-items: center; gap: 6px; font-size: var(--fs-sub); }
.ai-head span { color: var(--gray-600); }
.sp { color: var(--brand); }
.one { margin-top: var(--s-1); font-weight: 700; line-height: 1.6; }
.pc { display: grid; grid-template-columns: 1fr 1fr; gap: var(--s-5); margin-top: var(--s-4); }
.pc h3 { font-size: var(--fs-sub); color: var(--gray-700); }
.pc ul { list-style: none; margin: var(--s-1) 0 0; padding: 0; }
.pc li { display: flex; align-items: flex-start; gap: 6px; padding: 3px 0; }
.pc li svg { margin-top: 3px; }
.good { color: var(--success); } .bad { color: var(--gray-600); }
.tags { display: flex; flex-wrap: wrap; gap: var(--s-1) var(--s-3); margin-top: var(--s-2); font-size: var(--fs-sub); color: var(--gray-600); }
.none { margin-top: var(--s-1); font-size: var(--fs-sub); color: var(--gray-600); }

.review-head { margin-top: var(--s-5); }
.more { margin-top: var(--s-4); }
.sk { display: flex; flex-direction: column; gap: var(--s-4); margin-top: var(--s-4); }
.detail > .sk { margin-top: 0; }

.info-list { list-style: none; display: flex; flex-direction: column; gap: var(--s-3); margin: var(--s-5) 0 0; padding: 0; color: var(--gray-800); }
.info-list li { display: flex; gap: var(--s-2); }
.info-list svg { color: var(--gray-500); margin-top: 2px; }
.info-list.small { margin: 0; padding: var(--s-4); gap: var(--s-2); font-size: var(--fs-sub); }
.info-list.small svg { margin-top: 0; }

.side { position: sticky; top: calc(var(--nav-h) + var(--s-6)); display: flex; flex-direction: column; gap: var(--s-4); }
.acts { display: grid; grid-template-columns: 1fr 1fr; gap: var(--s-2); }
.write { grid-column: span 2; }
.faved { color: var(--brand-strong); }
.faved :deep(svg) { fill: currentColor; }
.mapcard { overflow: hidden; }
.mini { height: 180px; }
.histcard { padding: var(--s-4); }
.hist { display: grid; grid-template-columns: 26px 1fr 24px; align-items: center; gap: var(--s-2); margin-top: var(--s-2); font-size: var(--fs-sub); color: var(--gray-700); }
.hist .c { text-align: right; }
.confirm { display: grid; grid-template-columns: 1fr 2fr; gap: var(--s-2); margin-top: var(--s-5); }
@media (max-width: 1000px) {
  .detail { grid-template-columns: minmax(0, 1fr); gap: var(--s-6); }
  .side { position: static; }
}
@media (max-width: 640px) {
  .page { padding-left: var(--s-4); padding-right: var(--s-4); }
  .scorebox, .pc { grid-template-columns: 1fr; gap: var(--s-4); }
  .aspects { padding: var(--s-4) 0 0; border-left: 0; border-top: 1px solid var(--gray-200); }
}
</style>
