<script setup>
import Icon from './Icon.vue'
import Thumb from './Thumb.vue'
import ScoreLine from './ScoreLine.vue'
import { price } from '@/utils/score'
defineProps({ r: { type: Object, required: true }, oneLine: String })
defineEmits(['close'])
</script>
<template>
  <section class="pv" :aria-label="`${r.name} 미리보기`">
    <button type="button" class="icon-btn x" aria-label="미리보기 닫기" @click="$emit('close')"><Icon name="x" :size="18" /></button>
    <div class="top">
      <Thumb :src="r.thumbnailUrl" :category-id="r.categoryId" class="th" />
      <div class="info">
        <h2 class="name">{{ r.name }}</h2>
        <p class="meta">{{ r.districtName }} · {{ r.categoryName }} · {{ price(r.priceLevel) }}</p>
        <ScoreLine :r="r" />
      </div>
    </div>
    <p v-if="oneLine" class="ai"><Icon name="spark" :size="16" class="sp" /><span><b>AI 요약</b> {{ oneLine }}</span></p>
    <div class="acts">
      <RouterLink :to="`/restaurants/${r.restaurantId}`" class="btn btn-primary btn-sm">상세 보기</RouterLink>
      <RouterLink :to="`/restaurants/${r.restaurantId}/review`" class="btn btn-line btn-sm">후기 쓰기</RouterLink>
    </div>
  </section>
</template>
<style scoped>
.pv { position: relative; width: 360px; background: var(--white); border-radius: var(--r-lg); box-shadow: var(--sh-3); padding: var(--s-4); }
.x { position: absolute; right: var(--s-2); top: var(--s-2); }
.top { display: flex; gap: var(--s-3); align-items: center; }
.th { width: 76px; height: 76px; }
.info { min-width: 0; flex: 1; }
.name { font-size: var(--fs-body); padding-right: var(--s-6); white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.meta { font-size: var(--fs-sub); color: var(--gray-600); }
.ai { display: flex; gap: var(--s-2); margin-top: var(--s-3); padding: var(--s-3); border-radius: var(--r-md); background: var(--gray-50); font-size: var(--fs-sub); color: var(--gray-700); line-height: 1.6; }
.sp { color: var(--brand); margin-top: 2px; }
.ai b { color: var(--ink); }
.acts { display: grid; grid-template-columns: 1fr 1fr; gap: var(--s-2); margin-top: var(--s-3); }
</style>
