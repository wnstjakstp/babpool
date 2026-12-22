<script setup>
import Thumb from './Thumb.vue'
import ScoreLine from './ScoreLine.vue'
import { price } from '@/utils/score'
defineProps({ r: { type: Object, required: true }, active: Boolean })
</script>
<template>
  <button type="button" class="row" :class="{ active }" :aria-current="active || undefined">
    <Thumb :src="r.thumbnailUrl" :category-id="r.categoryId" class="th" />
    <span class="body">
      <b class="name">{{ r.name }}</b>
      <span class="meta">{{ r.districtName }} · {{ r.categoryName }} · {{ price(r.priceLevel) }}<template v-if="r.distanceM != null"> · {{ r.distanceM }}m</template></span>
      <ScoreLine :r="r" />
    </span>
  </button>
</template>
<style scoped>
.row { width: 100%; display: flex; gap: var(--s-4); align-items: center; padding: var(--s-3); border-radius: var(--r-md); text-align: left; transition: background var(--fast); }
.row:hover { background: var(--gray-50); }
.row.active { background: var(--brand-50); }
.row:focus-visible { outline-offset: -2px; }
.th { width: 72px; height: 72px; }
.body { min-width: 0; flex: 1; }
.name, .meta { display: block; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.name { font-weight: 700; }
.meta { font-size: var(--fs-sub); color: var(--gray-600); }
</style>
