<script setup>
// 09 마이페이지 — U04 내 정보 · U09 신뢰도 · U08 내 후기 · S08 찜
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import Icon from '@/components/Icon.vue'
import TrustLevel from '@/components/TrustLevel.vue'
import StarRating from '@/components/StarRating.vue'
import RestaurantRow from '@/components/RestaurantRow.vue'
import EmptyState from '@/components/EmptyState.vue'
import { userApi } from '@/api'
import { useAuthStore } from '@/stores/auth'
import { useToast } from '@/stores/toast'
import { fmtMonthDay, tone } from '@/utils/format'

const router = useRouter(); const auth = useAuthStore(); const toast = useToast()
const trust = ref(null); const reviews = ref(null); const favs = ref([]); const tab = ref('reviews')
const FACTORS = [['activity', '활동량 A', (t) => `후기 ${t.reviewCount}개`], ['helpful', '받은 공감 H', (t) => `가중 ${t.helpfulWeight}`],
  ['quality', '성실도 Q', (t) => `평균 ${t.avgContentLength}자 · 사진 ${Math.round(t.photoRatio * 100)}%`], ['tenure', '가입 기간 D', () => '180일 기준'],
  ['distribution', '별점 분포 S', (t) => `표준편차 ${t.ratingStddev}`], ['penalty', '신고 감점 P', (t) => (t.hiddenReviewCount ? `숨김 ${t.hiddenReviewCount}개` : '숨김 후기 없음')]]
const nextGap = (s) => { const n = Math.min(100, (Math.floor(s / 20) + 1) * 20); return (n - s).toFixed(1) }
const weight = (s) => (0.2 + (1.8 * s) / 100).toFixed(2)

onMounted(async () => {
  try {
    ;[trust.value, reviews.value, favs.value] = await Promise.all([userApi.trust(), userApi.reviews(auth.me.userId, { size: 20 }), userApi.favorites().catch(() => [])])
  } catch (e) { toast.show(e.message, 'error') }
})
async function logout() { await auth.logout(); toast.show('로그아웃했어요'); router.push('/') }
</script>

<template>
  <div class="page-gray">
    <div class="page grid">
      <aside class="col">
        <div class="card pad profile">
          <span class="avatar">{{ auth.me?.nickname?.[0] }}</span>
          <div><b>{{ auth.me?.nickname }}</b><p>{{ auth.me?.email }}</p></div>
        </div>
        <div class="card pad" v-if="trust">
          <div class="muted lbl">내 신뢰도</div>
          <div class="ts"><strong>{{ Number(trust.trustScore).toFixed(1) }}</strong><span>/ 100</span><TrustLevel :level="trust.trustLevel" style="margin-left:auto" /></div>
          <div class="track"><i :style="{ width: trust.trustScore + '%' }" /></div>
          <div class="under"><span>Lv{{ trust.trustLevel }}</span><span v-if="trust.trustLevel < 5">다음 등급까지 {{ nextGap(trust.trustScore) }}</span></div>
          <div class="wnote">내 후기 1개는 점수에 <b>{{ weight(trust.trustScore) }}배</b> 무게로 반영돼요</div>
        </div>
        <div class="card menu">
          <button @click="tab = 'favs'"><Icon name="heart" :size="19" />찜한 가게 {{ favs.length }}<Icon name="chev" :size="17" class="end" /></button>
          <button @click="logout"><Icon name="logout" :size="19" />로그아웃<Icon name="chev" :size="17" class="end" /></button>
        </div>
      </aside>

      <section class="col">
        <div class="card pad" v-if="trust">
          <div class="h"><b>신뢰도는 이렇게 계산돼요</b><span class="muted">매일 03:00 갱신</span></div>
          <div class="factors">
            <div v-for="[k, label, desc] in FACTORS" :key="k">
              <div class="f-top"><b>{{ label }}</b><span>{{ desc(trust) }}</span></div>
              <div class="track"><i :class="{ bad: k === 'penalty' }" :style="{ width: trust.factors[k] * 100 + '%' }" /></div>
            </div>
          </div>
          <p class="formula">T = 100 × (0.30A + 0.25H + 0.15Q + 0.10D + 0.20S) × (1 − P)</p>
        </div>

        <div class="card pad">
          <div class="seg"><button :class="{ on: tab === 'reviews' }" @click="tab = 'reviews'">내가 쓴 후기 {{ reviews?.totalElements ?? '' }}</button><button :class="{ on: tab === 'favs' }" @click="tab = 'favs'">찜 {{ favs.length }}</button></div>
          <template v-if="tab === 'reviews'">
            <EmptyState v-if="reviews && !reviews.content.length" icon="edit" title="아직 쓴 후기가 없어요" desc="후기를 쓰면 신뢰도가 쌓여요" />
            <RouterLink v-for="v in reviews?.content" :key="v.reviewId" :to="`/restaurants/${v.restaurantId}`" class="my-rv">
              <span class="th" :style="{ background: tone(v.restaurantId) }" />
              <div class="b"><div class="t"><b>{{ v.restaurantName }}</b><StarRating :model-value="Number(v.rating)" :size="13" /></div><p>{{ v.content }}</p></div>
              <span class="d">{{ fmtMonthDay(v.visitDate) }}</span>
            </RouterLink>
          </template>
          <template v-else>
            <EmptyState v-if="!favs.length" icon="heart" title="찜한 가게가 없어요" desc="가게 상세에서 하트를 눌러 보세요" />
            <RestaurantRow v-for="r in favs" :key="r.restaurantId" :r="r" @click="router.push(`/restaurants/${r.restaurantId}`)" />
          </template>
        </div>
      </section>
    </div>
  </div>
</template>

<style scoped>
.grid { display: grid; grid-template-columns: 380px 1fr; gap: 20px; align-items: start; }
.col { display: flex; flex-direction: column; gap: 14px; }
.pad { padding: 22px 24px; }
.profile { display: flex; align-items: center; gap: 14px; }
.avatar { width: 58px; height: 58px; border-radius: 50%; background: var(--brand-50); color: var(--brand); font-size: 24px; font-weight: 800; display: flex; align-items: center; justify-content: center; }
.profile b { font-size: 20px; } .profile p { font-size: 13px; color: var(--gray-600); margin-top: 2px; }
.lbl { font-size: 14px; font-weight: 700; }
.ts { display: flex; align-items: flex-end; gap: 6px; margin-top: 4px; }
.ts strong { font-size: 46px; font-weight: 900; letter-spacing: -0.04em; line-height: 1.1; } .ts span { font-size: 15px; color: var(--gray-500); padding-bottom: 8px; }
.track { height: 8px; border-radius: 4px; background: var(--gray-100); overflow: hidden; margin-top: 8px; }
.track i { display: block; height: 100%; border-radius: 4px; background: var(--brand); } .track i.bad { background: var(--danger); }
.under { display: flex; justify-content: space-between; font-size: 12px; color: var(--gray-400); margin-top: 6px; }
.wnote { margin-top: 16px; padding: 12px 14px; border-radius: 12px; background: var(--brand-50); font-size: 13px; color: #b55a14; }
.menu { padding: 6px; } .menu button { width: 100%; display: flex; align-items: center; gap: 10px; padding: 14px 16px; font-size: 15px; font-weight: 600; border-radius: 12px; }
.menu button:hover { background: var(--gray-50); } .menu :deep(svg) { color: var(--gray-500); } .end { margin-left: auto; }
.h { display: flex; align-items: baseline; gap: 8px; } .h b { font-size: 17px; } .h span { font-size: 12px; }
.factors { display: grid; grid-template-columns: 1fr 1fr; gap: 16px 36px; margin-top: 16px; }
.f-top { display: flex; justify-content: space-between; font-size: 13px; } .f-top span { color: var(--gray-600); }
.formula { margin-top: 18px; font-size: 12px; color: var(--gray-500); font-family: ui-monospace, monospace; }
.my-rv { display: flex; gap: 14px; align-items: center; padding: 14px 4px; border-bottom: 1px solid var(--gray-100); }
.my-rv:first-of-type { margin-top: 8px; }
.th { width: 56px; height: 56px; border-radius: 12px; flex: none; }
.b { flex: 1; min-width: 0; } .t { display: flex; gap: 8px; align-items: center; font-size: 15px; }
.b p { font-size: 13px; color: var(--gray-600); margin-top: 4px; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.d { font-size: 12px; color: var(--gray-400); }
</style>
