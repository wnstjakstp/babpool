<script setup>
// 05 음식점 상세 — S02 상세 · R01 후기 · AI01 요약 · 06 왜 이 점수(S03 모달)
import { ref, computed, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import Icon from '@/components/Icon.vue'
import ScoreBadge from '@/components/ScoreBadge.vue'
import ReviewItem from '@/components/ReviewItem.vue'
import KakaoMap from '@/components/KakaoMap.vue'
import RatingBasisModal from '@/components/RatingBasisModal.vue'
import EmptyState from '@/components/EmptyState.vue'
import { restaurantApi, reviewApi } from '@/api'
import { gradeOf, scoreText, price, parseJsonList } from '@/utils/score'
import { tone } from '@/utils/format'
import { useAuthStore } from '@/stores/auth'
import { useToast } from '@/stores/toast'

const route = useRoute(); const router = useRouter()
const auth = useAuthStore(); const toast = useToast()
const id = computed(() => Number(route.params.id))
const r = ref(null); const summary = ref(null); const summaryMsg = ref('')
const reviews = ref(null); const sort = ref('trust'); const page = ref(0)
const tab = ref('reviews'); const showBasis = ref(false)

const hist = computed(() => {
  const h = r.value?.ratingHist ? JSON.parse(r.value.ratingHist) : {}
  const total = Object.values(h).reduce((a, b) => a + b, 0) || 1
  return [5, 4, 3, 2, 1].map((s) => ({ s, c: h[s] || 0, p: ((h[s] || 0) / total) * 100 }))
})

async function loadReviews(append = false) {
  const res = await reviewApi.list(id.value, { sort: sort.value, page: page.value, size: 10 })
  reviews.value = append && reviews.value ? { ...res, content: [...reviews.value.content, ...res.content] } : res
}
async function load() {
  r.value = null; summary.value = null; page.value = 0
  // 상세·후기·요약을 동시에 부른다. 요약이 없으면(404 NO_SUMMARY) 안내 문구만 보여준다.
  const [detail] = await Promise.all([
    restaurantApi.detail(id.value),
    loadReviews(),
    restaurantApi.summary(id.value).then((s) => (summary.value = s)).catch((e) => (summaryMsg.value = e.message)),
  ])
  r.value = detail
}
watch(sort, () => { page.value = 0; loadReviews() })
watch(id, load)
onMounted(load)

const needLogin = () => { if (!auth.me) { router.push({ name: 'login', query: { redirect: route.fullPath } }); return true } return false }
async function toggleFav() {
  if (needLogin()) return
  try {
    r.value.favorite ? await restaurantApi.unfavorite(id.value) : await restaurantApi.favorite(id.value)
    r.value.favorite = !r.value.favorite; toast.show(r.value.favorite ? '찜했어요' : '찜을 취소했어요')
  } catch (e) { toast.show(e.message, 'error') }
}
async function helpful(v) {
  if (needLogin()) return
  try {
    v.helpedByMe ? await reviewApi.unhelpful(v.reviewId) : await reviewApi.helpful(v.reviewId)
    v.helpedByMe = !v.helpedByMe; v.helpfulCount += v.helpedByMe ? 1 : -1
  } catch (e) { toast.show(e.message, 'error') }
}
async function report(v) {
  if (needLogin()) return
  const reason = window.prompt('신고 사유를 골라 주세요: AD(광고) / ABUSE(욕설) / FALSE_INFO(허위) / ETC', 'AD')
  if (!reason) return
  try { await reviewApi.report(v.reviewId, { reason: reason.toUpperCase(), detail: '' }); toast.show('신고가 접수됐어요. 3건이 모이면 자동으로 숨겨져요') }
  catch (e) { toast.show(e.message, 'error') }
}
async function remove(v) {
  if (!window.confirm('후기를 삭제할까요? 밥풀 점수가 다시 계산돼요.')) return
  await reviewApi.remove(v.reviewId); toast.show('삭제했어요'); load()
}
function share() { navigator.clipboard?.writeText(location.href); toast.show('링크를 복사했어요') }
</script>

<template>
  <div class="page detail" v-if="r">
    <div class="main">
      <div class="crumb"><RouterLink to="/restaurants">음식점 목록</RouterLink> › {{ r.districtName }} › {{ r.categoryName }}</div>
      <div class="gallery">
        <div class="g big" :style="{ background: r.thumbnailUrl ? `center/cover url(${r.thumbnailUrl})` : tone(r.restaurantId) }" />
        <div class="g" :style="{ background: tone(r.restaurantId + 1) }" /><div class="g" :style="{ background: tone(r.restaurantId + 2) }" />
        <div class="g" :style="{ background: tone(r.restaurantId + 3) }" /><div class="g more"><Icon name="photo" :size="18" />사진 더보기</div>
      </div>

      <div class="title"><h1>{{ r.name }}</h1><span class="muted">{{ r.categoryName }} · {{ price(r.priceLevel) }}</span></div>

      <div class="scorebox">
        <div>
          <div class="lbl">밥풀 점수</div>
          <div class="big-score"><strong :class="gradeOf(r)">{{ scoreText(r) }}</strong><ScoreBadge :grade="gradeOf(r)" /></div>
        </div>
        <div class="divider" />
        <div class="facts">후기 {{ r.reviewCount }} · 반영 가중치 합 {{ r.weightSum }}<br />맛 {{ r.tasteAvg ?? '-' }} · 서비스 {{ r.serviceAvg ?? '-' }} · 분위기 {{ r.moodAvg ?? '-' }} · 가성비 {{ r.valueAvg ?? '-' }}</div>
        <button class="btn btn-tint btn-sm why" @click="showBasis = true">왜 이 점수? <Icon name="chev" :size="15" /></button>
      </div>

      <div class="tabs">
        <button :class="{ on: tab === 'reviews' }" @click="tab = 'reviews'">후기 {{ r.reviewCount }}</button>
        <button :class="{ on: tab === 'ai' }" @click="tab = 'ai'">AI 요약</button>
        <button :class="{ on: tab === 'info' }" @click="tab = 'info'">정보</button>
      </div>

      <section v-if="tab !== 'info'" class="ai-card">
        <div class="ai-head"><Icon name="spark" :size="15" />AI 후기 요약 <span v-if="summary">· 신뢰도 높은 후기 {{ summary.basedReviewCount }}개 기준</span></div>
        <template v-if="summary">
          <b class="one">{{ summary.oneLine }}</b>
          <div v-if="tab === 'ai'" class="pc">
            <div><em>좋은 점</em><p v-for="t in parseJsonList(summary.pros)" :key="t">{{ t }}</p></div>
            <div><em>아쉬운 점</em><p v-for="t in parseJsonList(summary.cons)" :key="t">{{ t }}</p></div>
          </div>
          <div class="tags"><span v-for="k in parseJsonList(summary.keywords)" :key="k" class="chip">{{ k }}</span></div>
        </template>
        <p v-else class="muted" style="font-size:14px;margin-top:6px">{{ summaryMsg || '후기가 5개 모이면 AI 요약이 생겨요' }}</p>
      </section>

      <section v-if="tab === 'reviews'">
        <div class="review-head">
          <div class="seg"><button :class="{ on: sort === 'trust' }" @click="sort = 'trust'">신뢰도순</button><button :class="{ on: sort === 'latest' }" @click="sort = 'latest'">최신순</button><button :class="{ on: sort === 'rating' }" @click="sort = 'rating'">별점순</button></div>
        </div>
        <EmptyState v-if="reviews && !reviews.content.length" icon="edit" title="아직 후기가 없어요" desc="첫 후기를 남겨 주세요. 후기가 쌓이면 밥풀 점수가 생겨요.">
          <RouterLink :to="`/restaurants/${id}/review`" class="btn btn-primary btn-sm">후기 쓰기</RouterLink>
        </EmptyState>
        <ReviewItem v-for="v in reviews?.content" :key="v.reviewId" :v="v" :mine="auth.me?.userId === v.userId"
                    @helpful="helpful" @report="report" @edit="router.push(`/reviews/${v.reviewId}/edit`)" @remove="remove" />
        <button v-if="reviews && page < reviews.totalPages - 1" class="btn btn-gray btn-block" style="margin-top:16px" @click="page++; loadReviews(true)">후기 더 보기</button>
      </section>

      <section v-if="tab === 'info'" class="info-list">
        <div><Icon name="pin" :size="18" />{{ r.roadAddress }}</div>
        <div><Icon name="clock" :size="18" />{{ r.openingHours || '영업시간 정보 없음' }}</div>
        <div><Icon name="phone" :size="18" />{{ r.phone || '전화번호 없음' }}</div>
      </section>
    </div>

    <aside class="side">
      <div class="card pad">
        <RouterLink :to="`/restaurants/${id}/review`" class="btn btn-primary btn-lg btn-block"><Icon name="edit" :size="18" />후기 쓰기</RouterLink>
        <div class="row2">
          <button class="btn btn-gray" :class="{ faved: r.favorite }" @click="toggleFav"><Icon name="heart" :size="17" />{{ r.favorite ? '찜함' : '찜하기' }}</button>
          <button class="btn btn-gray" @click="share"><Icon name="share" :size="17" />공유</button>
        </div>
      </div>
      <div class="card mapcard">
        <div class="mini"><KakaoMap :restaurants="[r]" :center="{ lat: r.lat, lng: r.lng }" :level="3" :interactive="false" /></div>
        <div class="info-list small">
          <div><Icon name="pin" :size="17" />{{ r.roadAddress }}</div>
          <div><Icon name="clock" :size="17" />{{ r.openingHours }}</div>
          <div><Icon name="phone" :size="17" />{{ r.phone }}</div>
        </div>
      </div>
      <div class="card pad">
        <b class="hist-title">별점 분포</b>
        <div v-for="h in hist" :key="h.s" class="hist"><span>{{ h.s }}점</span><i><em :style="{ width: h.p + '%' }" /></i><span class="c">{{ h.c }}</span></div>
      </div>
    </aside>

    <RatingBasisModal v-if="showBasis" :restaurant-id="id" @close="showBasis = false" />
  </div>
  <div v-else class="page"><div class="skeleton" style="height:360px" /></div>
</template>

<style scoped>
.detail { display: grid; grid-template-columns: 1fr 400px; gap: 36px; align-items: start; }
.crumb { font-size: 13px; color: var(--gray-500); }
.crumb a:hover { color: var(--ink); }
.gallery { display: grid; grid-template-columns: 2fr 1fr 1fr; grid-template-rows: 120px 120px; gap: 8px; margin-top: 12px; }
.g { border-radius: 14px; } .g.big { grid-row: span 2; border-radius: 18px; }
.g.more { background: var(--ink); color: #fff; display: flex; align-items: center; justify-content: center; gap: 6px; font-size: 14px; font-weight: 700; }
.title { display: flex; align-items: baseline; gap: 10px; margin-top: 24px; }
.title h1 { font-size: 30px; font-weight: 900; letter-spacing: -0.03em; }
.scorebox { display: flex; align-items: center; gap: 20px; margin-top: 16px; padding: 20px 22px; border-radius: 20px; background: var(--gray-50); }
.lbl { font-size: 13px; font-weight: 700; color: var(--gray-600); }
.big-score { display: flex; align-items: center; gap: 8px; }
.big-score strong { font-size: 42px; font-weight: 900; letter-spacing: -0.04em; }
.big-score strong.HONOR, .big-score strong.RECOMMENDED { color: var(--brand); }
.big-score strong.COLLECTING { font-size: 26px; color: var(--gray-500); }
.divider { width: 1px; height: 56px; background: var(--gray-200); }
.facts { font-size: 13px; color: var(--gray-600); line-height: 1.8; }
.why { margin-left: auto; }
.tabs { display: flex; gap: 26px; margin-top: 26px; border-bottom: 1px solid var(--gray-100); }
.tabs button { padding-bottom: 12px; font-size: 16px; font-weight: 700; color: var(--gray-400); border-bottom: 2px solid transparent; margin-bottom: -1px; }
.tabs button.on { color: var(--ink); border-color: var(--ink); }
.ai-card { margin-top: 16px; padding: 16px 18px; border-radius: 16px; background: var(--brand-50); }
.ai-head { display: flex; align-items: center; gap: 6px; font-size: 13px; font-weight: 800; color: var(--brand); }
.ai-head span { font-weight: 500; opacity: .8; }
.one { display: block; font-size: 16px; font-weight: 800; margin: 6px 0 10px; }
.pc { display: grid; grid-template-columns: 1fr 1fr; gap: 12px; margin-bottom: 10px; }
.pc em { font-style: normal; font-size: 12px; font-weight: 800; color: var(--gray-600); }
.pc p { font-size: 14px; margin-top: 4px; }
.tags { display: flex; gap: 6px; flex-wrap: wrap; } .tags .chip { height: 28px; font-size: 12px; }
.review-head { margin-top: 18px; }
.info-list { display: flex; flex-direction: column; gap: 12px; margin-top: 18px; font-size: 15px; color: var(--gray-800); }
.info-list div { display: flex; gap: 8px; align-items: center; } .info-list :deep(svg) { color: var(--gray-500); }
.info-list.small { margin: 0; padding: 16px 18px; font-size: 14px; gap: 10px; }
.side { position: sticky; top: calc(var(--nav-h) + 24px); display: flex; flex-direction: column; gap: 14px; }
.pad { padding: 18px; }
.row2 { display: flex; gap: 8px; margin-top: 8px; } .row2 .btn { flex: 1; }
.faved { color: var(--brand); } .faved :deep(svg) { fill: var(--brand); }
.mapcard { overflow: hidden; } .mini { height: 190px; }
.hist-title { font-size: 14px; }
.hist { display: flex; align-items: center; gap: 10px; font-size: 12px; color: var(--gray-600); margin-top: 8px; }
.hist > span:first-child { width: 24px; } .hist .c { width: 22px; text-align: right; }
.hist i { flex: 1; height: 8px; border-radius: 4px; background: var(--gray-100); overflow: hidden; }
.hist em { display: block; height: 100%; background: var(--brand); border-radius: 4px; }
</style>
