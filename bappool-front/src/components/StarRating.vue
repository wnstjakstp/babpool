<script setup>
// 별점 표시 겸 입력. readonly가 아니면 별의 왼쪽 절반을 누르면 0.5 단위로 입력된다.
// 키보드: Tab으로 들어와서 ← → (0.5점), Home·End
import { ref, computed } from 'vue'
const props = defineProps({ modelValue: { type: Number, default: 0 }, size: { type: Number, default: 16 }, readonly: { type: Boolean, default: true }, label: { type: String, default: '별점' } })
const emit = defineEmits(['update:modelValue'])
const hover = ref(0)
const shown = computed(() => hover.value || props.modelValue || 0)
const fill = (i) => (shown.value >= i ? 100 : shown.value >= i - 0.5 ? 50 : 0)
const STAR = 'M12 2.600l2.900 5.900 6.500.950-4.700 4.600 1.100 6.450L12 17.450 6.200 20.500l1.100-6.450-4.700-4.600 6.500-.950z'
const valueAt = (e, i) => { const b = e.currentTarget.getBoundingClientRect(); return e.clientX - b.left < b.width / 2 ? i - 0.5 : i }
const pick = (e, i) => { if (!props.readonly) emit('update:modelValue', valueAt(e, i)) }
const move = (e, i) => { if (!props.readonly) hover.value = valueAt(e, i) }
function key(e) {
  if (props.readonly) return
  const v = props.modelValue || 0
  const next = { ArrowRight: v + 0.5, ArrowUp: v + 0.5, ArrowLeft: v - 0.5, ArrowDown: v - 0.5, Home: 0.5, End: 5 }[e.key]
  if (next == null) return
  e.preventDefault(); hover.value = 0
  emit('update:modelValue', Math.min(5, Math.max(0.5, next)))
}
const a11y = computed(() => (props.readonly
  ? { role: 'img', 'aria-label': `${props.label} ${props.modelValue}점` }
  : { role: 'slider', tabindex: 0, 'aria-label': props.label, 'aria-valuemin': 0, 'aria-valuemax': 5, 'aria-valuenow': props.modelValue || 0, 'aria-valuetext': props.modelValue ? `${props.modelValue}점` : '선택 안 함' }))
</script>
<template>
  <span class="stars" :class="{ editable: !readonly }" v-bind="a11y" @mouseleave="hover = 0" @keydown="key">
    <span v-for="i in 5" :key="i" class="star" :style="{ width: size + 'px', height: size + 'px' }" @click="pick($event, i)" @mousemove="move($event, i)">
      <svg viewBox="0 0 24 24" :width="size" :height="size" class="bg"><path :d="STAR" /></svg>
      <span class="fg" :style="{ width: fill(i) + '%' }"><svg viewBox="0 0 24 24" :width="size" :height="size"><path :d="STAR" /></svg></span>
    </span>
  </span>
</template>
<style scoped>
.stars { display: inline-flex; flex: none; line-height: 0; border-radius: var(--r-xs); }
.star { position: relative; display: block; }
svg { display: block; fill: currentColor; stroke: currentColor; stroke-width: 1; stroke-linejoin: round; }
.bg { color: var(--gray-200); }
.fg { position: absolute; left: 0; top: 0; overflow: hidden; color: var(--gold); }
.editable .star { cursor: pointer; }
.editable .bg { color: var(--gray-300); }
</style>
