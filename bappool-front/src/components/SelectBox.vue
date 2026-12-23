<script setup>
// 모양을 통일한 선택 상자. <SelectBox v-model="x" label="정렬"><option …/></SelectBox>
import Icon from './Icon.vue'
const model = defineModel({ type: [Number, String, null] })
defineProps({ label: { type: String, required: true }, plain: Boolean })
</script>
<template>
  <span class="sel" :class="{ plain }">
    <select v-model="model" :aria-label="label"><slot /></select>
    <Icon name="down" :size="16" class="ar" />
  </span>
</template>
<style scoped>
.sel { position: relative; display: inline-flex; flex: none; }
select { appearance: none; height: 40px; padding: 0 36px 0 var(--s-4); border: 1px solid var(--gray-300); border-radius: var(--r-md); background: var(--white); font-size: var(--fs-sub); font-weight: 600; color: var(--gray-800); cursor: pointer; transition: border-color var(--fast), background var(--fast); }
select:hover { border-color: var(--gray-400); }
.ar { position: absolute; right: 12px; top: 50%; transform: translateY(-50%); color: var(--gray-600); pointer-events: none; }
.plain select { height: 36px; padding: 0 24px 0 var(--s-2); border-color: transparent; background: transparent; }
.plain select:hover { background: var(--gray-100); }
.plain .ar { right: 4px; }
</style>
