<script setup>
// 가게 대표 이미지. 사진이 없거나 깨지면 카테고리 아이콘을 보여준다.
import { ref, computed, watch } from 'vue'
import Icon from './Icon.vue'
const props = defineProps({ src: { type: String, default: null }, category: { type: String, default: '' }, icon: { type: Number, default: 28 } })
const broken = ref(false)
// 목록·지도 응답에는 categoryId가 없어서 이름으로 고른다. 모르는 이름이면 9(기타)
const NAMES = ['한식', '일식', '중식', '양식', '아시안', '분식', '카페', '술집', '기타']
const no = computed(() => NAMES.indexOf(props.category) + 1 || 9)
watch(() => props.src, () => { broken.value = false })
</script>
<template>
  <span class="thumb" :class="'t' + (no % 3)">
    <img v-if="src && !broken" :src="src" alt="" loading="lazy" @error="broken = true" />
    <Icon v-else :name="'cat' + no" :size="icon" :stroke="1.6" />
  </span>
</template>
<style scoped>
.thumb { display: flex; align-items: center; justify-content: center; flex: none; overflow: hidden; border-radius: var(--r-md); color: var(--thumb-ink); background: var(--thumb-1); }
.t1 { background: var(--thumb-2); }
.t2 { background: var(--thumb-3); }
img { width: 100%; height: 100%; object-fit: cover; }
</style>
