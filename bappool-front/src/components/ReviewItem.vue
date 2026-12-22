<script setup>
import { ref, computed } from 'vue'
import Icon from './Icon.vue'
import StarRating from './StarRating.vue'
import TrustLevel from './TrustLevel.vue'
import { fmtDate } from '@/utils/format'
const props = defineProps({ v: { type: Object, required: true }, mine: Boolean })
const emit = defineEmits(['helpful', 'report', 'edit', 'remove'])
const open = ref(false)
const long = computed(() => (props.v.content?.length || 0) > 160 || (props.v.content?.split('\n').length || 0) > 3)
</script>
<template>
  <article class="rv">
    <header>
      <span class="avatar">{{ v.nickname?.[0] }}</span>
      <div>
        <div class="who"><b>{{ v.nickname }}</b><TrustLevel :level="v.trustLevel" /></div>
        <div class="date">{{ fmtDate(v.visitDate) }} 방문</div>
      </div>
      <div v-if="v.appliedWeight != null" class="w" title="이 후기가 밥풀 점수에 반영된 무게">점수 반영 <b class="num">{{ Number(v.appliedWeight).toFixed(2) }}배</b></div>
    </header>
    <div class="rating"><StarRating :model-value="Number(v.rating)" :size="18" /><b class="num">{{ Number(v.rating).toFixed(1) }}</b></div>
    <p class="content" :class="{ clamp: long && !open }">{{ v.content }}</p>
    <button v-if="long" type="button" class="more" :aria-expanded="open" @click="open = !open">{{ open ? '접기' : '더 보기' }}</button>
    <div v-if="v.imageUrls?.length" class="imgs"><img v-for="(u, i) in v.imageUrls" :key="u" :src="u" :alt="`${v.nickname}님의 후기 사진 ${i + 1}`" loading="lazy" /></div>
    <footer>
      <button type="button" class="act" :class="{ on: v.helpedByMe }" :aria-pressed="!!v.helpedByMe" @click="emit('helpful', v)"><Icon name="thumb" :size="16" />도움돼요 {{ v.helpfulCount }}</button>
      <template v-if="mine">
        <button type="button" class="act" @click="emit('edit', v)"><Icon name="edit" :size="16" />수정</button>
        <button type="button" class="act" @click="emit('remove', v)"><Icon name="trash" :size="16" />삭제</button>
      </template>
      <button v-else type="button" class="act" @click="emit('report', v)"><Icon name="flag" :size="16" />신고</button>
    </footer>
  </article>
</template>
<style scoped>
.rv { padding: var(--s-5) 0 var(--s-4); border-bottom: 1px solid var(--gray-200); }
header { display: flex; align-items: center; gap: var(--s-3); }
.who { display: flex; gap: var(--s-2); align-items: center; }
.date { font-size: var(--fs-sub); color: var(--gray-600); }
.w { margin-left: auto; font-size: var(--fs-sub); color: var(--gray-600); }
.w b { color: var(--ink); margin-left: 2px; }
.rating { display: flex; align-items: center; gap: var(--s-2); margin: var(--s-3) 0 var(--s-2); }
.content { line-height: 1.7; color: var(--gray-800); white-space: pre-wrap; max-width: 68ch; }
.clamp { display: -webkit-box; -webkit-line-clamp: 3; -webkit-box-orient: vertical; overflow: hidden; }
.more { font-size: var(--fs-sub); font-weight: 600; color: var(--gray-600); min-height: 28px; }
.more:hover { color: var(--ink); }
.imgs { display: flex; gap: var(--s-2); margin-top: var(--s-3); }
.imgs img { width: 96px; height: 96px; object-fit: cover; border-radius: var(--r-md); }
footer { display: flex; gap: var(--s-1); margin: var(--s-2) 0 0 calc(var(--s-2) * -1); }
.act { display: flex; align-items: center; gap: 6px; height: 36px; padding: 0 var(--s-2); border-radius: var(--r-sm); font-size: var(--fs-sub); font-weight: 600; color: var(--gray-600); transition: background var(--fast), color var(--fast); }
.act:hover { background: var(--gray-100); color: var(--ink); }
.act.on { color: var(--brand-strong); }
</style>
