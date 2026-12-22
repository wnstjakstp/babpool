<script setup>
// 06 "왜 이 점수?" — S03 응답을 그대로 보여준다.
import { ref, onMounted } from 'vue'
import BaseModal from './BaseModal.vue'
import EmptyState from './EmptyState.vue'
import TrustLevel from './TrustLevel.vue'
import StarRating from './StarRating.vue'
import { restaurantApi } from '@/api'
const props = defineProps({ restaurantId: { type: Number, required: true } })
const emit = defineEmits(['close'])
const d = ref(null); const error = ref('')
async function load() {
  error.value = ''
  try { d.value = await restaurantApi.rating(props.restaurantId) } catch (e) { error.value = e.message || '잠시 후 다시 시도해 주세요' }
}
onMounted(load)
const pct = (w) => Math.min(100, (Number(w) / 2) * 100)
</script>
<template>
  <BaseModal title="왜 이 점수일까요?" :width="640" @close="emit('close')">
    <p class="desc">믿을 만한 리뷰어의 후기일수록 점수에 더 크게 반영해요. 운영자도 점수를 직접 바꿀 수 없어요.</p>
    <template v-if="d">
      <dl class="cmp">
        <div class="main"><dt>밥풀 점수</dt><dd class="num">{{ d.collecting ? '수집 중' : Number(d.weightedScore).toFixed(2) }}</dd><p>신뢰도를 반영한 점수 · 후기 {{ d.reviewCount }}개</p></div>
        <div><dt>단순 평균</dt><dd class="num">{{ d.simpleAvg != null ? Number(d.simpleAvg).toFixed(2) : '-' }}</dd><p>모든 후기를 똑같이 계산한 참고값</p></div>
      </dl>
      <template v-if="d.topReviews?.length">
        <h3>점수에 크게 반영된 후기</h3>
        <ul>
          <li v-for="t in d.topReviews" :key="t.reviewId">
            <span class="nm"><b>{{ t.nickname }}</b><TrustLevel :level="t.trustLevel" /></span>
            <StarRating :model-value="Number(t.rating)" :size="14" />
            <span class="track"><i :class="t.trustLevel < 3 ? 'soft' : 'accent'" :style="{ width: pct(t.appliedWeight) + '%' }" /></span>
            <b class="wv num">{{ Number(t.appliedWeight).toFixed(2) }}배</b>
          </li>
        </ul>
      </template>
      <div class="formula">
        <b>계산 방법</b>
        <p>후기 가중치 w = (0.2 + 1.8 × 신뢰도 ÷ 100) × 방문 시점 계수</p>
        <p>밥풀 점수 = (Σ w × 별점 + {{ d.priorWeight }} × {{ Number(d.priorMean).toFixed(2) }}) ÷ (Σ w + {{ d.priorWeight }}) <span class="muted">· 현재 Σ w = {{ d.weightSum }}</span></p>
        <p class="note">신규 계정이 5점을 몰아줘도 가중치가 작아 점수가 크게 흔들리지 않아요.</p>
      </div>
    </template>
    <EmptyState v-else-if="error" icon="alert" title="점수 근거를 불러오지 못했어요" :desc="error"><button type="button" class="btn btn-gray btn-sm" @click="load">다시 시도</button></EmptyState>
    <div v-else class="load"><div class="skeleton" style="height:112px" /><div class="skeleton" style="height:180px" /><div class="skeleton" style="height:112px" /></div>
  </BaseModal>
</template>
<style scoped>
.desc { font-size: var(--fs-sub); color: var(--gray-600); margin-top: var(--s-1); }
.cmp { display: grid; grid-template-columns: 1fr 1fr; gap: var(--s-3); margin: var(--s-4) 0 0; }
.cmp > div { border-radius: var(--r-md); background: var(--gray-50); padding: var(--s-4); }
.cmp dt { font-size: var(--fs-sub); font-weight: 700; color: var(--gray-700); }
.cmp dd { margin: 0; font-size: var(--fs-score-lg); font-weight: 800; letter-spacing: -0.03em; line-height: 1.25; color: var(--gray-600); }
.cmp p { font-size: var(--fs-sub); color: var(--gray-600); }
.cmp .main { background: var(--brand-50); }
.cmp .main dd { color: var(--brand-strong); }
.cmp .main p { color: var(--gray-700); }
h3 { font-size: var(--fs-body); margin-top: var(--s-5); }
ul { list-style: none; margin: var(--s-1) 0 0; padding: 0; }
li { display: grid; grid-template-columns: 190px auto 1fr 52px; align-items: center; gap: var(--s-3); height: 36px; }
.nm { display: flex; gap: var(--s-2); align-items: center; }
.wv { font-size: var(--fs-sub); text-align: right; }
.formula { margin-top: var(--s-4); border-radius: var(--r-md); background: var(--gray-50); padding: var(--s-4); font-size: var(--fs-sub); line-height: 1.8; color: var(--gray-800); }
.note { color: var(--gray-600); }
.load { display: flex; flex-direction: column; gap: var(--s-3); margin-top: var(--s-4); }
</style>
