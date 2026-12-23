<script setup>
// 09 마이페이지 — U04 내 정보 · U09 신뢰도 · U08 내 후기 · S08 찜 · U06 탈퇴
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import Icon from '@/components/Icon.vue'
import TrustLevel from '@/components/TrustLevel.vue'
import StarRating from '@/components/StarRating.vue'
import RestaurantRow from '@/components/RestaurantRow.vue'
import EmptyState from '@/components/EmptyState.vue'
import Thumb from '@/components/Thumb.vue'
import BaseModal from '@/components/BaseModal.vue'
import { userApi, restaurantApi } from '@/api'
import { useAuthStore } from '@/stores/auth'
import { useToast } from '@/stores/toast'
import { fmtDate } from '@/utils/format'

const router = useRouter(); const auth = useAuthStore(); const toast = useToast()
const trust = ref(null); const reviews = ref(null); const favs = ref([]); const tab = ref('reviews')
const moreBusy = ref(false); const leaving = ref(false); const leaveBusy = ref(false) // 후기 더 보기 · 탈퇴 모달
const FACTORS = [['activity', '활동량 A', (t) => `후기 ${t.reviewCount}개`], ['helpful', '받은 공감 H', (t) => `가중 ${t.helpfulWeight}`],
  ['quality', '성실도 Q', (t) => `평균 ${t.avgContentLength}자 · 사진 ${Math.round(t.photoRatio * 100)}%`], ['tenure', '가입 기간 D', () => '180일 기준'],
  ['distribution', '별점 분포 S', (t) => `표준편차 ${t.ratingStddev}`], ['penalty', '신고 감점 P', (t) => (t.hiddenReviewCount ? `숨김 ${t.hiddenReviewCount}개` : '숨김 후기 없음')]]
const SIZE = 10
const nextGap = (s) => { const n = Math.min(100, (Math.floor(s / 20) + 1) * 20); return (n - s).toFixed(1) }
const weight = (s) => (0.2 + (1.8 * s) / 100).toFixed(2)

onMounted(async () => {
  try {
    ;[trust.value, reviews.value, favs.value] = await Promise.all([userApi.trust(), userApi.reviews(auth.me.userId, { page: 0, size: SIZE }), userApi.favorites().catch(() => [])])
    loadShops(reviews.value.content)
  } catch (e) { toast.show(e.message, 'error') }
})
const hasMore = computed(() => !!reviews.value && reviews.value.page + 1 < reviews.value.totalPages)
async function more() {
  moreBusy.value = true
  try {
    const res = await userApi.reviews(auth.me.userId, { page: reviews.value.page + 1, size: SIZE })
    reviews.value = { ...res, content: [...reviews.value.content, ...res.content] }
    loadShops(res.content)
  } catch (e) { toast.show(e.message || '후기를 더 불러오지 못했어요', 'error') } finally { moreBusy.value = false }
}
// 내 후기 응답에는 가게 사진이 없어서 상세(S02)에서 가져온다. 같은 가게는 한 번만 부르고, 실패하면 기본 아이콘이 나온다
const shops = ref({})
function loadShops(list) {
  const ids = [...new Set(list.map((v) => v.restaurantId))].filter((id) => !shops.value[id])
  ids.forEach((id) => restaurantApi.detail(id).then((r) => { shops.value[id] = r }).catch(() => {}))
}
async function withdraw() {
  leaveBusy.value = true
  try { await auth.withdraw(); leaving.value = false; toast.show('탈퇴했어요. 그동안 고마웠어요'); router.push('/') }
  catch (e) { toast.show(e.message || '탈퇴하지 못했어요', 'error') } finally { leaveBusy.value = false }
}
async function logout() { await auth.logout(); toast.show('로그아웃했어요'); router.push('/') }
</script>

<template>
  <div class="page-gray">
    <div class="page grid">
      <aside class="col">
        <div class="card pad profile">
          <span class="avatar">{{ auth.me?.nickname?.[0] }}</span>
          <div><h1>{{ auth.me?.nickname }}</h1><p>{{ auth.me?.email }}</p></div>
        </div>
        <div class="card pad" v-if="trust">
          <h2 class="lbl">내 신뢰도</h2>
          <div class="ts"><strong>{{ Number(trust.trustScore).toFixed(1) }}</strong><span class="of">/ 100</span><TrustLevel :level="trust.trustLevel" class="mylv" /></div>
          <div class="track big"><i class="accent" :style="{ width: trust.trustScore + '%' }" /></div>
          <div class="under"><span>Lv{{ trust.trustLevel }}</span><span v-if="trust.trustLevel < 5">다음 등급까지 {{ nextGap(trust.trustScore) }}</span></div>
          <div class="wnote">내 후기 1개는 점수에 <b>{{ weight(trust.trustScore) }}배</b> 무게로 반영돼요</div>
        </div>
        <div class="card menu">
          <button type="button" @click="tab = 'favs'"><Icon name="heart" :size="19" />찜한 가게 {{ favs.length }}<Icon name="chev" :size="17" class="end" /></button>
          <button type="button" @click="logout"><Icon name="logout" :size="19" />로그아웃<Icon name="chev" :size="17" class="end" /></button>
        </div>
        <button type="button" class="leave" @click="leaving = true">회원 탈퇴</button>
      </aside>

      <section class="col">
        <div class="card pad" v-if="trust">
          <div class="h"><h2>신뢰도는 이렇게 계산돼요</h2><span class="muted">매일 03:00 갱신</span></div>
          <div class="factors">
            <div v-for="[k, label, desc] in FACTORS" :key="k">
              <div class="f-top"><b>{{ label }}</b><span>{{ desc(trust) }}</span></div>
              <div class="track"><i :class="{ bad: k === 'penalty' }" :style="{ width: trust.factors[k] * 100 + '%' }" /></div>
            </div>
          </div>
          <p class="formula">T = 100 × (0.30A + 0.25H + 0.15Q + 0.10D + 0.20S) × (1 − P)</p>
        </div>

        <div class="card pad">
          <div class="seg"><button type="button" :aria-pressed="tab === 'reviews'" :class="{ on: tab === 'reviews' }" @click="tab = 'reviews'">내가 쓴 후기 {{ reviews?.totalElements ?? '' }}</button><button type="button" :aria-pressed="tab === 'favs'" :class="{ on: tab === 'favs' }" @click="tab = 'favs'">찜 {{ favs.length }}</button></div>
          <template v-if="tab === 'reviews'">
            <EmptyState v-if="reviews && !reviews.content.length" icon="edit" title="아직 쓴 후기가 없어요" desc="후기를 쓰면 신뢰도가 쌓여요"><RouterLink to="/restaurants" class="btn btn-gray btn-sm">가게 둘러보기</RouterLink></EmptyState>
            <RouterLink v-for="v in reviews?.content" :key="v.reviewId" :to="`/restaurants/${v.restaurantId}`" class="my-rv">
              <Thumb :src="shops[v.restaurantId]?.thumbnailUrl" :category="shops[v.restaurantId]?.categoryName" :icon="24" class="th" />
              <div class="b"><div class="t"><b>{{ v.restaurantName }}</b><StarRating :model-value="Number(v.rating)" :size="13" /></div><p>{{ v.content }}</p></div>
              <span class="d">{{ fmtDate(v.visitDate) }}</span>
            </RouterLink>
            <button v-if="hasMore" type="button" class="btn btn-gray btn-block more" :disabled="moreBusy" @click="more">{{ moreBusy ? '불러오는 중…' : `후기 더 보기 (${reviews.content.length}/${reviews.totalElements})` }}</button>
          </template>
          <template v-else>
            <EmptyState v-if="!favs.length" icon="heart" title="찜한 가게가 없어요" desc="가게 상세에서 하트를 눌러 보세요"><RouterLink to="/restaurants" class="btn btn-gray btn-sm">가게 둘러보기</RouterLink></EmptyState>
            <RestaurantRow v-for="r in favs" :key="r.restaurantId" :r="r" @click="router.push(`/restaurants/${r.restaurantId}`)" />
          </template>
        </div>
      </section>
    </div>
    <BaseModal v-if="leaving" title="정말 탈퇴할까요?" :width="400" @close="leaving = false">
      <p class="leave-d">탈퇴하면 이 계정으로 다시 로그인할 수 없고, 되돌릴 수 없어요. 쓴 후기는 '탈퇴한 사용자' 이름으로 남아요.</p>
      <div class="leave-acts">
        <button type="button" class="btn btn-gray" @click="leaving = false">취소</button>
        <button type="button" class="btn btn-danger" :disabled="leaveBusy" @click="withdraw">{{ leaveBusy ? '처리 중…' : '탈퇴하기' }}</button>
      </div>
    </BaseModal>
  </div>
</template>

<style scoped>
.grid { display: grid; grid-template-columns: 360px minmax(0, 1fr); gap: var(--s-4); align-items: start; }
.col { display: flex; flex-direction: column; gap: var(--s-4); min-width: 0; }
.profile { display: flex; align-items: center; gap: var(--s-4); }
.profile .avatar { width: 56px; height: 56px; font-size: 20px; }
.profile h1 { font-size: 20px; }
.profile p { font-size: var(--fs-sub); color: var(--gray-600); }
.lbl { font-size: var(--fs-sub); color: var(--gray-700); letter-spacing: 0; }
.ts { display: flex; align-items: center; gap: 6px; margin-top: var(--s-1); }
.ts strong { font-size: var(--fs-score-lg); font-weight: 800; letter-spacing: -0.04em; line-height: 1.1; font-variant-numeric: tabular-nums; }
.ts .of { color: var(--gray-600); align-self: flex-end; padding-bottom: 6px; }
.mylv { margin-left: auto; }
.track { margin-top: var(--s-2); }
.track.big { height: 8px; }
.under { display: flex; justify-content: space-between; font-size: var(--fs-sub); color: var(--gray-600); margin-top: 6px; }
.wnote { margin-top: var(--s-4); padding: var(--s-3) var(--s-4); border-radius: var(--r-md); background: var(--gray-50); font-size: var(--fs-sub); color: var(--gray-700); }
.wnote b { color: var(--ink); }
.menu { padding: 6px; }
.menu button { width: 100%; display: flex; align-items: center; gap: var(--s-3); height: 48px; padding: 0 var(--s-4); font-weight: 600; border-radius: var(--r-md); transition: background var(--fast); }
.menu button:hover { background: var(--gray-100); }
.menu svg { color: var(--gray-600); }
.menu .end { margin-left: auto; color: var(--gray-500); }
.h { display: flex; align-items: baseline; gap: var(--s-2); }
.h span { font-size: var(--fs-sub); }
.factors { display: grid; grid-template-columns: 1fr 1fr; gap: var(--s-4) var(--s-6); margin-top: var(--s-4); }
.f-top { display: flex; justify-content: space-between; font-size: var(--fs-sub); }
.f-top span { color: var(--gray-600); }
.formula { margin-top: var(--s-5); font-size: var(--fs-sub); color: var(--gray-600); font-variant-numeric: tabular-nums; }
.my-rv { display: flex; gap: var(--s-4); align-items: center; margin: 0 calc(var(--s-3) * -1); padding: var(--s-3); border-radius: var(--r-md); transition: background var(--fast); }
.my-rv:hover { background: var(--gray-50); }
.seg + .my-rv { margin-top: var(--s-3); }
.th { width: 56px; height: 56px; }
.b { flex: 1; min-width: 0; }
.t { display: flex; gap: var(--s-2); align-items: center; }
.b p { color: var(--gray-700); font-size: var(--fs-sub); margin-top: 2px; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.d { font-size: var(--fs-sub); color: var(--gray-600); font-variant-numeric: tabular-nums; }
.more { margin-top: var(--s-4); }
.leave { align-self: flex-start; min-height: 36px; padding: 0 var(--s-4); font-size: var(--fs-sub); color: var(--gray-600); text-decoration: underline; text-underline-offset: 3px; }
.leave:hover { color: var(--danger); }
.leave-d { margin-top: var(--s-3); line-height: 1.6; color: var(--gray-700); }
.leave-acts { display: flex; gap: var(--s-2); margin-top: var(--s-5); }
.leave-acts .btn { flex: 1; }
@media (max-width: 1000px) { .grid { grid-template-columns: minmax(0, 1fr); } }
</style>
