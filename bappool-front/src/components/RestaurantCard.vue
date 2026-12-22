<script setup>
import Icon from './Icon.vue'
import ScoreBadge from './ScoreBadge.vue'
import { gradeOf, scoreText, price } from '@/utils/score'
import { tone } from '@/utils/format'
defineProps({ r: { type: Object, required: true } })
defineEmits(['fav'])
</script>
<template>
  <RouterLink :to="`/restaurants/${r.restaurantId}`" class="card rc">
    <div class="img" :style="{ background: r.thumbnailUrl ? `center/cover url(${r.thumbnailUrl})` : tone(r.restaurantId) }">
      <button class="fav" :class="{ on: r.favorite }" @click.prevent="$emit('fav', r)"><Icon name="heart" :size="18" /></button>
    </div>
    <div class="body">
      <b>{{ r.name }}</b>
      <div class="meta">{{ r.districtName }} · {{ r.categoryName }} · {{ price(r.priceLevel) }}</div>
      <div class="score"><strong :class="gradeOf(r)">{{ scoreText(r) }}</strong><ScoreBadge :grade="gradeOf(r)" small /></div>
      <div class="sub">후기 {{ r.reviewCount }} · 반영 가중치 합 {{ r.weightSum }}</div>
    </div>
  </RouterLink>
</template>
<style scoped>
.rc { display: block; overflow: hidden; transition: transform .15s, box-shadow .15s; }
.rc:hover { transform: translateY(-3px); box-shadow: var(--sh-2); }
.img { height: 156px; position: relative; }
.fav { position: absolute; right: 12px; top: 12px; width: 36px; height: 36px; border-radius: 50%; background: rgba(255,255,255,.92); color: var(--gray-500); display: flex; align-items: center; justify-content: center; }
.fav.on { color: var(--brand); }
.fav.on :deep(svg) { fill: var(--brand); }
.body { padding: 14px 16px 16px; }
b { display: block; font-size: 16px; font-weight: 800; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.meta { font-size: 13px; color: var(--gray-600); margin: 3px 0 9px; }
.score { display: flex; align-items: center; gap: 6px; }
strong { font-size: 20px; font-weight: 800; }
strong.HONOR, strong.RECOMMENDED { color: var(--brand); }
strong.COLLECTING { font-size: 14px; color: var(--gray-500); }
.sub { font-size: 12px; color: var(--gray-400); margin-top: 6px; }
</style>
