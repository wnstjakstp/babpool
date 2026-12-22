<script setup>
// 06 "왜 이 점수?" — S03 응답을 그대로 보여준다.
import { ref, onMounted } from 'vue'
import Icon from './Icon.vue'
import TrustLevel from './TrustLevel.vue'
import { restaurantApi } from '@/api'
const props = defineProps({ restaurantId: { type: Number, required: true } })
const emit = defineEmits(['close'])
const d = ref(null)
onMounted(async () => { d.value = await restaurantApi.rating(props.restaurantId) })
const pct = (w) => Math.min(100, (Number(w) / 2) * 100)
</script>
<template>
  <Teleport to="body">
    <div class="dim" @click.self="emit('close')">
      <div class="modal">
        <div class="head"><span class="ic"><Icon name="shield" :size="20" /></span><b>왜 이 점수일까요?</b><button class="x" @click="emit('close')"><Icon name="x" :size="22" /></button></div>
        <p class="desc">밥풀 점수는 리뷰어의 신뢰도만큼 가중해서 계산해요. 운영자도 점수를 직접 바꿀 수 없어요.</p>
        <template v-if="d">
          <div class="cmp">
            <div class="box main"><span>밥풀 점수</span><strong>{{ d.collecting ? '수집 중' : Number(d.weightedScore).toFixed(2) }}</strong><small>신뢰 가중 · 후기 {{ d.reviewCount }}개 · Σw {{ d.weightSum }}</small></div>
            <div class="box"><span>단순 평균 · 참고</span><strong>{{ d.simpleAvg != null ? Number(d.simpleAvg).toFixed(2) : '-' }}</strong><small>모든 후기를 똑같이 계산</small></div>
          </div>
          <div class="sub">점수에 크게 반영된 후기</div>
          <div v-for="t in d.topReviews" :key="t.reviewId" class="bar">
            <span class="nm"><b>{{ t.nickname }}</b><TrustLevel :level="t.trustLevel" /></span>
            <span class="st">★ {{ Number(t.rating).toFixed(1) }}</span>
            <span class="track"><i :style="{ width: pct(t.appliedWeight) + '%' }" :class="{ low: t.trustLevel < 3 }" /></span>
            <b class="wv">{{ Number(t.appliedWeight).toFixed(2) }}</b>
          </div>
          <div class="formula">
            <b>계산 방법</b>
            <div>후기 가중치 w = (0.2 + 1.8 × 신뢰도 / 100) × 방문 시점 계수</div>
            <div>밥풀 점수 = (Σ w × 별점 + {{ d.priorWeight }} × {{ Number(d.priorMean).toFixed(2) }}) ÷ (Σ w + {{ d.priorWeight }})</div>
            <div class="muted">신규 계정이 5점을 몰아줘도 가중치가 작아 점수가 크게 흔들리지 않아요.</div>
          </div>
        </template>
        <div v-else class="skeleton" style="height:260px;margin-top:20px" />
        <button class="btn btn-primary btn-block" style="margin-top:18px" @click="emit('close')">확인</button>
      </div>
    </div>
  </Teleport>
</template>
<style scoped>
.dim { position: fixed; inset: 0; z-index: 80; background: rgba(0,0,0,.42); display: flex; align-items: center; justify-content: center; animation: f .15s; }
@keyframes f { from { opacity: 0 } }
.modal { width: 640px; max-width: calc(100vw - 32px); max-height: calc(100vh - 48px); overflow: auto; background: #fff; border-radius: var(--r-xl); padding: 28px 30px; box-shadow: var(--sh-3); }
.head { display: flex; align-items: center; gap: 10px; }
.ic { width: 38px; height: 38px; border-radius: 12px; background: var(--brand-50); color: var(--brand); display: flex; align-items: center; justify-content: center; }
.head b { font-size: 21px; } .x { margin-left: auto; color: var(--gray-500); }
.desc { font-size: 14px; color: var(--gray-600); margin-top: 10px; line-height: 1.6; }
.cmp { display: flex; gap: 10px; margin-top: 20px; }
.box { flex: 1; border-radius: 18px; background: var(--gray-50); padding: 16px 18px; display: flex; flex-direction: column; gap: 2px; }
.box span { font-size: 13px; font-weight: 700; color: var(--gray-600); }
.box strong { font-size: 38px; font-weight: 900; letter-spacing: -0.03em; color: var(--gray-400); }
.box small { font-size: 12px; color: var(--gray-500); }
.box.main { background: var(--brand-50); } .box.main span, .box.main strong { color: var(--brand); }
.sub { font-size: 15px; font-weight: 800; margin: 22px 0 4px; }
.bar { display: flex; align-items: center; gap: 10px; margin-top: 12px; font-size: 13px; }
.nm { width: 170px; display: flex; gap: 6px; align-items: center; } .st { width: 44px; color: var(--gray-600); }
.track { flex: 1; height: 8px; border-radius: 4px; background: var(--gray-100); overflow: hidden; }
.track i { display: block; height: 100%; border-radius: 4px; background: var(--brand); } .track i.low { background: var(--gray-400); }
.wv { width: 40px; text-align: right; }
.formula { margin-top: 18px; border-radius: 16px; background: var(--gray-50); padding: 14px 16px; font-size: 13px; line-height: 1.9; color: var(--gray-800); }
</style>
