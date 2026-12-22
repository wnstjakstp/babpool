<script setup>
// 빈 상태·오류 안내. 버튼은 slot으로 넣는다. 오류일 때는 icon="alert"
import Icon from './Icon.vue'
defineProps({ icon: { type: String, default: 'search' }, title: String, desc: String })
</script>
<template>
  <div class="empty" :role="icon === 'alert' ? 'alert' : undefined">
    <Icon :name="icon" :size="32" :stroke="1.6" class="ic" />
    <b class="t">{{ title }}</b>
    <p v-if="desc" class="d">{{ desc }}</p>
    <div v-if="$slots.default" class="actions"><slot /></div>
  </div>
</template>
<style scoped>
.empty { display: flex; flex-direction: column; align-items: center; text-align: center; padding: var(--s-7) var(--s-5); }
.ic { color: var(--gray-500); }
.t { margin-top: var(--s-4); font-size: var(--fs-body); font-weight: 700; }
.d { margin-top: var(--s-1); font-size: var(--fs-sub); color: var(--gray-600); line-height: 1.6; max-width: 300px; }
.actions { display: flex; gap: var(--s-2); margin-top: var(--s-4); }
</style>
