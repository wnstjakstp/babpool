<script setup>
import Icon from './Icon.vue'
defineProps({ icon: { type: String, default: 'search' }, title: String, desc: String })
</script>
<template>
  <div class="empty">
    <div class="ic"><Icon :name="icon" :size="26" /></div>
    <b>{{ title }}</b>
    <p v-if="desc">{{ desc }}</p>
    <div class="actions"><slot /></div>
  </div>
</template>
<style scoped>
.empty { display: flex; flex-direction: column; align-items: center; text-align: center; padding: 48px 20px; gap: 8px; }
.ic { width: 56px; height: 56px; border-radius: 18px; background: var(--gray-100); color: var(--gray-500); display: flex; align-items: center; justify-content: center; margin-bottom: 6px; }
b { font-size: 16px; }
p { font-size: 14px; color: var(--gray-600); line-height: 1.6; max-width: 280px; }
.actions { display: flex; gap: 8px; margin-top: 10px; }
</style>
