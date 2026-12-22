<script setup>
// 점수 → 배지 → 후기 수. 모든 화면에서 이 순서와 모양을 똑같이 쓴다.
// 평가 수집 중이면 점수 대신 "평가 수집 중" 배지만 보여준다.
import ScoreBadge from './ScoreBadge.vue'
import { gradeOf, scoreText } from '@/utils/score'
defineProps({ r: { type: Object, required: true }, large: Boolean, count: { type: Boolean, default: true } })
</script>
<template>
  <span class="line" :class="{ large }">
    <strong v-if="gradeOf(r) !== 'COLLECTING'" class="value num" :class="gradeOf(r)">{{ scoreText(r) }}</strong>
    <ScoreBadge :grade="gradeOf(r)" />
    <span v-if="count" class="count">후기 {{ r.reviewCount ?? 0 }}</span>
  </span>
</template>
<style scoped>
.line { display: flex; align-items: center; gap: var(--s-2); min-height: 28px; }
.value { font-size: var(--fs-score-md); font-weight: 800; letter-spacing: -0.02em; line-height: 1.2; color: var(--ink); }
.value.HONOR, .value.RECOMMENDED { color: var(--brand-strong); }
.value.BELOW { color: var(--gray-600); }
.count { font-size: var(--fs-sub); color: var(--gray-600); }
.large { min-height: 52px; gap: var(--s-3); }
.large .value { font-size: var(--fs-score-lg); letter-spacing: -0.03em; }
</style>
