<script setup>
import { useToast } from '@/stores/toast'
const toast = useToast()
</script>
<template>
  <div class="host">
    <TransitionGroup name="t">
      <div v-for="t in toast.items" :key="t.id" class="toast" :class="t.type">{{ t.message }}</div>
    </TransitionGroup>
  </div>
</template>
<style scoped>
.host { position: fixed; left: 50%; bottom: 32px; transform: translateX(-50%); z-index: 100; display: flex; flex-direction: column; gap: 8px; align-items: center; }
.toast { padding: 13px 20px; border-radius: 14px; background: rgba(25,31,40,.94); color: #fff; font-size: 14px; font-weight: 600; box-shadow: var(--sh-2); }
.toast.error { background: #e5384a; }
.t-enter-active, .t-leave-active { transition: all .25s; }
.t-enter-from, .t-leave-to { opacity: 0; transform: translateY(10px); }
</style>
