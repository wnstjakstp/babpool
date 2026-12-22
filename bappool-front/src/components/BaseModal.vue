<script setup>
// 모달 공통 틀: Esc·바깥 클릭으로 닫기, 포커스 가두기, 닫으면 원래 버튼으로 포커스 복귀
import { ref, onMounted, onBeforeUnmount } from 'vue'
import Icon from './Icon.vue'
defineProps({ title: { type: String, required: true }, width: { type: Number, default: 440 } })
const emit = defineEmits(['close'])
const box = ref(null)
let opener = null
function key(e) {
  if (e.key === 'Escape') { e.stopPropagation(); return emit('close') }
  if (e.key !== 'Tab') return
  const f = [...box.value.querySelectorAll('button:not(:disabled), a[href], input, textarea, select')]
  const first = f[0], last = f[f.length - 1], cur = document.activeElement
  if (e.shiftKey && (cur === first || cur === box.value)) { e.preventDefault(); last.focus() }
  else if (!e.shiftKey && cur === last) { e.preventDefault(); first.focus() }
}
onMounted(() => { opener = document.activeElement; box.value.focus(); document.body.style.overflow = 'hidden' })
onBeforeUnmount(() => { document.body.style.overflow = ''; opener?.focus?.() })
</script>
<template>
  <Teleport to="body">
    <div class="dim" @mousedown.self="emit('close')" @keydown="key">
      <div ref="box" class="modal" role="dialog" aria-modal="true" :aria-label="title" tabindex="-1" :style="{ width: width + 'px' }">
        <div class="head"><h2>{{ title }}</h2><button type="button" class="icon-btn" aria-label="닫기" @click="emit('close')"><Icon name="x" :size="20" /></button></div>
        <slot />
      </div>
    </div>
  </Teleport>
</template>
<style scoped>
.dim { position: fixed; inset: 0; z-index: 80; background: var(--dim); display: flex; align-items: center; justify-content: center; animation: dim var(--fast) ease-out; }
.modal { max-width: calc(100vw - 32px); max-height: calc(100vh - 48px); overflow: auto; background: var(--white); border-radius: var(--r-xl); padding: var(--s-5); box-shadow: var(--sh-3); outline: 0; animation: up var(--slow) var(--ease); }
.head { display: flex; align-items: center; justify-content: space-between; }
.head .icon-btn { margin-right: calc(var(--s-2) * -1); }
@keyframes dim { from { opacity: 0 } }
@keyframes up { from { transform: translateY(12px) } }
@media (prefers-reduced-motion: reduce) { .modal { animation: none; } }
</style>
