<script setup>
// 리뷰어 신뢰도 등급. 높을수록 진해진다 (회색 → 연한 금색 → 검정+금색)
import { LEVEL } from '@/utils/score'
defineProps({ level: { type: Number, default: 1 } })
</script>
<template>
  <span class="lv" :class="'l' + level"><b>Lv{{ level }}</b>{{ LEVEL[level] }}</span>
</template>
<style scoped>
.lv { display: inline-flex; align-items: center; gap: var(--s-1); flex: none; height: 22px; padding: 0 7px; border-radius: var(--r-xs); font-size: var(--fs-badge); font-weight: 600; line-height: 1; white-space: nowrap; background: var(--gray-100); color: var(--gray-700); }
.lv b { font-weight: 800; }
.l3 { background: var(--gray-200); color: var(--gray-800); }
.l4 { background: var(--gold-50); color: var(--gold-ink); }
.l5 { background: var(--ink); color: var(--white); }
.l5 b { color: var(--gold); }
</style>
