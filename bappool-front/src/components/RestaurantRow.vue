<script setup>
import ScoreBadge from './ScoreBadge.vue'
import { gradeOf, scoreText, price } from '@/utils/score'
import { tone } from '@/utils/format'
defineProps({ r: { type: Object, required: true }, active: Boolean })
</script>
<template>
  <div class="row" :class="{ active }">
    <div class="thumb" :style="{ background: r.thumbnailUrl ? `center/cover url(${r.thumbnailUrl})` : tone(r.restaurantId) }" />
    <div class="body">
      <b class="name">{{ r.name }}</b>
      <div class="meta">{{ r.districtName }} · {{ r.categoryName }} · {{ price(r.priceLevel) }}<span v-if="r.distanceM != null"> · {{ r.distanceM }}m</span></div>
      <div class="score">
        <strong :class="gradeOf(r)">{{ scoreText(r) }}</strong>
        <ScoreBadge :grade="gradeOf(r)" small />
        <span class="cnt">후기 {{ r.reviewCount }}</span>
      </div>
    </div>
  </div>
</template>
<style scoped>
.row { display: flex; gap: 14px; align-items: center; padding: 12px; border-radius: 16px; cursor: pointer; transition: background .15s; }
.row:hover { background: var(--gray-50); }
.row.active { background: var(--brand-50); }
.thumb { width: 72px; height: 72px; border-radius: 14px; flex: none; }
.body { min-width: 0; flex: 1; }
.name { display: block; font-size: 16px; font-weight: 700; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.meta { font-size: 13px; color: var(--gray-600); margin: 3px 0 7px; }
.score { display: flex; align-items: center; gap: 6px; }
strong { font-size: 17px; font-weight: 800; color: var(--ink); }
strong.HONOR, strong.RECOMMENDED { color: var(--brand); }
strong.COLLECTING { font-size: 13px; color: var(--gray-500); }
.cnt { font-size: 12px; color: var(--gray-400); }
</style>
