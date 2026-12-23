<script setup>
import { onMounted, ref } from 'vue'
import Icon from './Icon.vue'
defineProps({ districts: { type: Array, default: () => [] }, modelValue: { type: Number, default: null } })
const emit = defineEmits(['update:modelValue', 'close', 'locate'])
const pop = ref(null)
onMounted(() => pop.value.focus())
</script>
<template>
  <div ref="pop" class="pop" role="dialog" aria-label="지역 선택" tabindex="-1" @keydown.esc="emit('close')">
    <div class="head"><h2>지역 선택</h2><span class="city">서울특별시</span><button type="button" class="icon-btn x" aria-label="지역 선택 닫기" @click="emit('close')"><Icon name="x" :size="20" /></button></div>
    <button type="button" class="btn btn-line btn-sm btn-block" @click="emit('locate')"><Icon name="locate" :size="18" class="loc" />내 위치 주변으로 보기</button>
    <div class="grid">
      <button v-for="d in districts" :key="d.districtId" type="button" class="gu" :class="{ on: d.districtId === modelValue }" :aria-pressed="d.districtId === modelValue" @click="emit('update:modelValue', d.districtId)">
        {{ d.name }}<small v-if="d.restaurantCount != null">{{ d.restaurantCount }}곳</small>
      </button>
    </div>
  </div>
</template>
<style scoped>
.pop { width: 456px; background: var(--white); border-radius: var(--r-lg); box-shadow: var(--sh-3); padding: var(--s-4); outline: 0; }
.head { display: flex; align-items: center; gap: var(--s-2); margin-bottom: var(--s-3); }
.city { font-size: var(--fs-sub); color: var(--gray-600); }
.x { margin-left: auto; }
.loc { color: var(--brand); }
.grid { display: grid; grid-template-columns: repeat(5, 1fr); gap: var(--s-1); margin-top: var(--s-3); }
.gu { display: flex; flex-direction: column; align-items: center; justify-content: center; height: 56px; border-radius: var(--r-sm); font-size: var(--fs-sub); font-weight: 600; color: var(--gray-800); transition: background var(--fast); }
.gu small { font-size: var(--fs-badge); font-weight: 500; color: var(--gray-600); }
.gu:hover { background: var(--gray-100); }
.gu.on { background: var(--brand-50); color: var(--brand-strong); font-weight: 700; box-shadow: inset 0 0 0 1px var(--brand-strong); }
.gu.on small { color: inherit; }
</style>
