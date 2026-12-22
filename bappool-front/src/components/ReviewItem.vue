<script setup>
import { ref } from 'vue'
import Icon from './Icon.vue'
import StarRating from './StarRating.vue'
import TrustLevel from './TrustLevel.vue'
import { fmtDate } from '@/utils/format'
const props = defineProps({ v: { type: Object, required: true }, mine: Boolean })
const emit = defineEmits(['helpful', 'report', 'edit', 'remove'])
const open = ref(false)
</script>
<template>
  <article class="rv">
    <header>
      <span class="avatar">{{ v.nickname?.[0] }}</span>
      <div>
        <div class="who"><b>{{ v.nickname }}</b><TrustLevel :level="v.trustLevel" /></div>
        <div class="date">{{ fmtDate(v.visitDate) }} 방문</div>
      </div>
      <span v-if="v.appliedWeight != null" class="w" title="이 후기가 밥풀 점수에 반영된 무게">반영 가중치 <b>{{ Number(v.appliedWeight).toFixed(2) }}</b></span>
    </header>
    <div class="rating"><StarRating :model-value="Number(v.rating)" :size="15" /><b>{{ Number(v.rating).toFixed(1) }}</b></div>
    <p class="content" :class="{ clamp: !open }" @click="open = !open">{{ v.content }}</p>
    <div v-if="v.imageUrls?.length" class="imgs"><img v-for="u in v.imageUrls" :key="u" :src="u" alt="" /></div>
    <footer>
      <button :class="{ on: v.helpedByMe }" @click="emit('helpful', v)"><Icon name="thumb" :size="15" />도움돼요 {{ v.helpfulCount }}</button>
      <template v-if="mine">
        <button @click="emit('edit', v)"><Icon name="edit" :size="15" />수정</button>
        <button @click="emit('remove', v)"><Icon name="trash" :size="15" />삭제</button>
      </template>
      <button v-else @click="emit('report', v)"><Icon name="flag" :size="15" />신고</button>
    </footer>
  </article>
</template>
<style scoped>
.rv { padding: 20px 0; border-bottom: 1px solid var(--gray-100); }
header { display: flex; align-items: center; gap: 10px; }
.avatar { width: 38px; height: 38px; border-radius: 50%; background: var(--brand-50); color: var(--brand); font-weight: 800; display: flex; align-items: center; justify-content: center; flex: none; }
.who { display: flex; gap: 6px; align-items: center; font-size: 14px; }
.date { font-size: 12px; color: var(--gray-400); margin-top: 2px; }
.w { margin-left: auto; font-size: 12px; color: var(--gray-600); background: var(--gray-50); border-radius: 8px; padding: 5px 9px; }
.w b { color: var(--ink); }
.rating { display: flex; align-items: center; gap: 6px; margin: 12px 0 8px; font-size: 14px; }
.content { font-size: 15px; line-height: 1.7; color: var(--gray-800); white-space: pre-wrap; cursor: pointer; }
.clamp { display: -webkit-box; -webkit-line-clamp: 3; -webkit-box-orient: vertical; overflow: hidden; }
.imgs { display: flex; gap: 8px; margin-top: 12px; }
.imgs img { width: 84px; height: 84px; object-fit: cover; border-radius: 12px; }
footer { display: flex; gap: 16px; margin-top: 12px; }
footer button { display: flex; align-items: center; gap: 5px; font-size: 13px; color: var(--gray-500); }
footer button:hover, footer button.on { color: var(--brand); }
</style>
