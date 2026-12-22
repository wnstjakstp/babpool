<script setup>
// 별점 표시 겸 입력. readonly가 아니면 별의 왼쪽 절반을 누르면 0.5 단위로 입력된다.
import { ref, computed } from 'vue'
const props = defineProps({ modelValue: { type: Number, default: 0 }, size: { type: Number, default: 16 }, readonly: { type: Boolean, default: true } })
const emit = defineEmits(['update:modelValue'])
const hover = ref(0)
const shown = computed(() => hover.value || props.modelValue || 0)
const fill = (i) => (shown.value >= i ? 100 : shown.value >= i - 0.5 ? 50 : 0)
function pick(e, i) {
  if (props.readonly) return
  const half = e.offsetX < e.currentTarget.clientWidth / 2
  emit('update:modelValue', half ? i - 0.5 : i)
}
function move(e, i) {
  if (props.readonly) return
  hover.value = e.offsetX < e.currentTarget.clientWidth / 2 ? i - 0.5 : i
}
</script>
<template>
  <span class="stars" :class="{ editable: !readonly }" @mouseleave="hover = 0">
    <span v-for="i in 5" :key="i" class="star" :style="{ fontSize: size + 'px' }" @click="pick($event, i)" @mousemove="move($event, i)">
      <span class="bg">★</span><span class="fg" :style="{ width: fill(i) + '%' }">★</span>
    </span>
  </span>
</template>
<style scoped>
.stars { display: inline-flex; gap: 1px; line-height: 1; }
.star { position: relative; display: inline-block; }
.editable .star { cursor: pointer; }
.bg { color: var(--gray-200); }
.fg { position: absolute; left: 0; top: 0; overflow: hidden; color: var(--gold); white-space: nowrap; }
.editable .fg { color: var(--brand); }
</style>
