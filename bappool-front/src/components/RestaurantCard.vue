<script setup>
import Icon from './Icon.vue'
import Thumb from './Thumb.vue'
import ScoreLine from './ScoreLine.vue'
import { price } from '@/utils/score'
defineProps({ r: { type: Object, required: true } })
defineEmits(['fav'])
</script>
<template>
  <article class="card rc">
    <RouterLink :to="`/restaurants/${r.restaurantId}`" class="link">
      <Thumb :src="r.thumbnailUrl" :category-id="r.categoryId" :icon="44" class="img" />
      <div class="body">
        <h2 class="name">{{ r.name }}</h2>
        <p class="meta">{{ r.districtName }} · {{ r.categoryName }} · {{ price(r.priceLevel) }}</p>
        <ScoreLine :r="r" />
      </div>
    </RouterLink>
    <button type="button" class="fav" :class="{ on: r.favorite }" :aria-label="`${r.name} 찜하기`" :aria-pressed="!!r.favorite" @click="$emit('fav', r)"><Icon name="heart" :size="20" /></button>
  </article>
</template>
<style scoped>
.rc { position: relative; transition: border-color var(--fast), box-shadow var(--slow); }
.rc:hover { border-color: transparent; box-shadow: var(--sh-2); }
.link { display: block; border-radius: var(--r-lg); }
.img { width: 100%; height: 132px; border-radius: 15px 15px 0 0; }
.body { padding: var(--s-4); }
.name { font-size: var(--fs-body); white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.meta { font-size: var(--fs-sub); color: var(--gray-600); margin-bottom: var(--s-2); }
.fav { position: absolute; right: var(--s-3); top: var(--s-3); width: 40px; height: 40px; border-radius: 50%; background: var(--white); color: var(--gray-600); display: flex; align-items: center; justify-content: center; transition: color var(--fast), transform var(--fast) var(--ease); }
.fav:hover, .fav.on { color: var(--brand-strong); }
.fav:active { transform: scale(0.92); }
.fav.on :deep(svg) { fill: currentColor; }
</style>
