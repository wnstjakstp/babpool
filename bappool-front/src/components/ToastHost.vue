<script setup>
import Icon from './Icon.vue'
import { useToast } from '@/stores/toast'
const toast = useToast()
</script>
<template>
  <div class="host" role="status" aria-live="polite">
    <TransitionGroup name="t">
      <div v-for="t in toast.items" :key="t.id" class="toast" :class="t.type"><Icon v-if="t.type === 'error'" name="alert" :size="18" />{{ t.message }}</div>
    </TransitionGroup>
  </div>
</template>
<style scoped>
.host { position: fixed; left: 50%; bottom: var(--s-6); transform: translateX(-50%); z-index: 100; display: flex; flex-direction: column; gap: var(--s-2); align-items: center; pointer-events: none; }
.toast { display: flex; align-items: center; gap: var(--s-2); max-width: min(480px, calc(100vw - 32px)); padding: var(--s-3) var(--s-4); border-radius: var(--r-md); background: var(--ink); color: var(--white); font-size: var(--fs-body); font-weight: 600; box-shadow: var(--sh-2); }
.toast.error { background: var(--danger); }
.t-enter-active, .t-leave-active { transition: opacity var(--slow), transform var(--slow) var(--ease); }
.t-enter-from, .t-leave-to { opacity: 0; transform: translateY(8px); }
</style>
