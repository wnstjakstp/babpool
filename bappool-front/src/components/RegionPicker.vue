<script setup>
import Icon from './Icon.vue'
defineProps({ districts: { type: Array, default: () => [] }, modelValue: { type: Number, default: null } })
const emit = defineEmits(['update:modelValue', 'close', 'locate'])
</script>
<template>
  <div class="pop">
    <div class="head"><b>지역 선택</b><span>서울특별시</span><button class="x" @click="emit('close')"><Icon name="x" :size="20" /></button></div>
    <button class="locate" @click="emit('locate')"><Icon name="locate" :size="18" />내 위치 주변으로 보기 <em>반경 1km</em></button>
    <div class="grid">
      <button v-for="d in districts" :key="d.districtId" :class="{ on: d.districtId === modelValue }" @click="emit('update:modelValue', d.districtId)">
        {{ d.name }}<small>{{ d.restaurantCount ?? '' }}곳</small>
      </button>
    </div>
  </div>
</template>
<style scoped>
.pop { width: 440px; background: #fff; border-radius: 20px; box-shadow: var(--sh-3); padding: 20px; }
.head { display: flex; align-items: center; gap: 8px; }
.head b { font-size: 17px; } .head span { font-size: 13px; color: var(--gray-500); }
.x { margin-left: auto; color: var(--gray-500); }
.locate { width: 100%; display: flex; align-items: center; gap: 8px; margin-top: 14px; padding: 12px 14px; border-radius: 14px; background: var(--brand-50); color: var(--brand); font-size: 14px; font-weight: 700; }
.locate em { font-style: normal; font-weight: 500; opacity: .75; }
.grid { display: grid; grid-template-columns: repeat(5, 1fr); gap: 6px; margin-top: 14px; }
.grid button { display: flex; flex-direction: column; align-items: center; gap: 2px; padding: 10px 0; border-radius: 12px; background: var(--gray-50); font-size: 14px; font-weight: 600; color: var(--gray-800); transition: background .12s; }
.grid button:hover { background: var(--gray-100); }
.grid button.on { background: var(--brand); color: #fff; font-weight: 800; }
small { font-size: 11px; opacity: .7; font-weight: 600; }
</style>
