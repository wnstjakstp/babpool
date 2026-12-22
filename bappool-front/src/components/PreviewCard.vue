<script setup>
import Icon from './Icon.vue'
import ScoreBadge from './ScoreBadge.vue'
import { gradeOf, scoreText, price } from '@/utils/score'
import { tone } from '@/utils/format'
defineProps({ r: { type: Object, required: true }, oneLine: String })
defineEmits(['close'])
</script>
<template>
  <div class="pv">
    <button class="x" @click="$emit('close')"><Icon name="x" :size="18" /></button>
    <div class="top">
      <div class="thumb" :style="{ background: tone(r.restaurantId) }" />
      <div class="info">
        <b>{{ r.name }}</b>
        <div class="meta">{{ r.categoryName }} · {{ price(r.priceLevel) }} · {{ r.districtName }}</div>
        <div class="score"><strong :class="gradeOf(r)">{{ scoreText(r) }}</strong><ScoreBadge :grade="gradeOf(r)" small /><span>후기 {{ r.reviewCount }}</span></div>
      </div>
    </div>
    <div v-if="oneLine" class="ai"><Icon name="spark" :size="15" />{{ oneLine }}</div>
    <div class="acts">
      <RouterLink :to="`/restaurants/${r.restaurantId}`" class="btn btn-primary btn-sm" style="flex:1">상세 보기</RouterLink>
      <RouterLink :to="`/restaurants/${r.restaurantId}/review`" class="btn btn-line btn-sm" style="flex:1">후기 쓰기</RouterLink>
    </div>
  </div>
</template>
<style scoped>
.pv { position: relative; width: 340px; background: #fff; border-radius: 20px; box-shadow: var(--sh-3); padding: 16px; }
.x { position: absolute; right: 12px; top: 12px; color: var(--gray-400); }
.top { display: flex; gap: 12px; }
.thumb { width: 76px; height: 76px; border-radius: 14px; flex: none; }
b { font-size: 17px; font-weight: 800; display: block; padding-right: 20px; }
.meta { font-size: 13px; color: var(--gray-600); margin: 3px 0 7px; }
.score { display: flex; align-items: center; gap: 6px; }
.score span { font-size: 12px; color: var(--gray-400); }
strong { font-size: 20px; font-weight: 800; }
strong.HONOR, strong.RECOMMENDED { color: var(--brand); }
.ai { display: flex; gap: 6px; align-items: flex-start; margin-top: 12px; padding: 10px 12px; border-radius: 12px; background: var(--gray-50); font-size: 13px; color: var(--gray-700); line-height: 1.5; }
.ai :deep(svg) { color: var(--brand); margin-top: 2px; }
.acts { display: flex; gap: 8px; margin-top: 12px; }
</style>
