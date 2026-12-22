<script setup>
// 가게 대표 이미지. 사진이 없거나 깨지면 카테고리 아이콘을 보여준다.
import { ref, watch } from 'vue'
import Icon from './Icon.vue'
const props = defineProps({ src: { type: String, default: null }, categoryId: { type: Number, default: 1 }, icon: { type: Number, default: 28 } })
const broken = ref(false)
watch(() => props.src, () => { broken.value = false })
</script>
<template>
  <span class="thumb" :class="'t' + (categoryId % 3)">
    <img v-if="src && !broken" :src="src" alt="" loading="lazy" @error="broken = true" />
    <Icon v-else :name="'cat' + (categoryId >= 1 && categoryId <= 9 ? categoryId : 9)" :size="icon" :stroke="1.6" />
  </span>
</template>
<style scoped>
.thumb { display: flex; align-items: center; justify-content: center; flex: none; overflow: hidden; border-radius: var(--r-md); color: var(--thumb-ink); background: var(--thumb-1); }
.t1 { background: var(--thumb-2); }
.t2 { background: var(--thumb-3); }
img { width: 100%; height: 100%; object-fit: cover; }
</style>
