<script setup>
import { LEVEL } from '@/utils/score'
defineProps({ level: { type: Number, default: 1 } })
</script>
<template>
  <span class="lv" :class="'l' + level">Lv{{ level }} {{ LEVEL[level] }}</span>
</template>
<style scoped>
.lv { display: inline-flex; align-items: center; height: 20px; padding: 0 6px; border-radius: 6px; font-size: 11px; font-weight: 700; white-space: nowrap; background: var(--gray-100); color: var(--gray-600); }
.l3, .l4 { background: var(--brand-50); color: var(--brand); }
.l5 { background: var(--brand); color: #fff; }
</style>
