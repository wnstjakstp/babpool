<script setup>
import { BADGE } from '@/utils/score'
defineProps({ grade: { type: String, default: 'COLLECTING' } })
</script>
<template>
  <span class="badge" :class="BADGE[grade]?.cls">{{ BADGE[grade]?.label }}</span>
</template>
<style scoped>
.badge { display: inline-flex; align-items: center; flex: none; height: 22px; padding: 0 7px; border-radius: var(--r-xs); font-size: var(--fs-badge); font-weight: 700; line-height: 1; white-space: nowrap; }
.honor { background: var(--gold); color: var(--ink); }
.rec { background: var(--brand-50); color: var(--brand-strong); }
.normal { background: var(--gray-100); color: var(--gray-700); }
.below { background: var(--white); color: var(--gray-600); box-shadow: inset 0 0 0 1px var(--gray-200); }
.collecting { background: var(--white); color: var(--gray-600); border: 1px dashed var(--gray-400); }
</style>
