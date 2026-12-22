<script setup>
import { BADGE } from '@/utils/score'
defineProps({ grade: { type: String, default: 'COLLECTING' }, small: Boolean })
</script>
<template>
  <span class="badge" :class="[BADGE[grade]?.cls, { small }]">{{ BADGE[grade]?.label }}</span>
</template>
<style scoped>
.badge { display: inline-flex; align-items: center; height: 24px; padding: 0 8px; border-radius: 7px; font-size: 12px; font-weight: 700; white-space: nowrap; }
.badge.small { height: 21px; font-size: 11px; padding: 0 7px; }
.honor { background: var(--brand); color: #fff; }
.rec { background: var(--brand-50); color: var(--brand); }
.normal { background: var(--gray-100); color: var(--gray-700); }
.below { background: var(--gray-50); color: var(--gray-500); }
.collecting { background: #fff; color: var(--gray-500); box-shadow: inset 0 0 0 1px var(--gray-300); }
</style>
