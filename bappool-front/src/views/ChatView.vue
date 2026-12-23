<script setup>
// 08 AI 챗봇 — AI02 대화 · 추천 가게를 오른쪽 지도에 번호 핀으로 표시
import { ref, nextTick, computed, watch, onMounted } from 'vue'
import { storeToRefs } from 'pinia'
import Icon from '@/components/Icon.vue'
import KakaoMap from '@/components/KakaoMap.vue'
import Thumb from '@/components/Thumb.vue'
import ScoreBadge from '@/components/ScoreBadge.vue'
import { useChatStore } from '@/stores/chat'
import { useAuthStore } from '@/stores/auth'
import { gradeOf, scoreText, PRICE_MAX } from '@/utils/score'

// 대화 내용은 스토어에 있다. 이 화면을 나갔다 와도 그대로 남는다
const chat = useChatStore(); const auth = useAuthStore()
chat.sync(auth.me?.userId)
const { msgs, sending } = storeToRefs(chat)
const input = ref('')
const box = ref(null); const mapRef = ref(null)
const recs = computed(() => [...msgs.value].reverse().find((m) => m.recs?.length)?.recs || [])
const labels = computed(() => Object.fromEntries(recs.value.map((r, i) => [r.restaurantId, { no: i + 1, name: r.name }])))
const quick = ['강남역 혼밥하기 좋은 일식', '마포 데이트하기 좋은 양식', '종로 가성비 한식']

function send(text = input.value) {
  if (!text.trim() || sending.value) return
  input.value = ''
  chat.send(text)
}
watch(() => msgs.value.length, scroll)
watch(recs, showOnMap)
onMounted(scroll)
// 추천이 바뀌었거나, 돌아와서 지도가 준비되면 추천 가게가 모두 보이게 맞춘다
function showOnMap() { mapRef.value?.fitTo(recs.value) }
// AI가 질문에서 뽑은 조건 → "강남구 · 일식 · 2만원 이하" (빈 값은 빼고 이어 붙인다)
function condText(c) {
  if (!c) return ''
  return [c.district, c.category, PRICE_MAX[c.maxPrice]].filter(Boolean).join(' · ')
}

function scroll() { nextTick(() => box.value && (box.value.scrollTop = box.value.scrollHeight)) }
</script>

<template>
  <div class="chat">
    <section class="left">
      <header><span class="logo"><Icon name="spark" :size="20" /></span><div><h1>밥풀 AI</h1><p>우리 DB의 신뢰 점수만 근거로 추천해요</p></div>
        <button v-if="msgs.length > 1" type="button" class="btn btn-line btn-sm new" @click="chat.reset()">새 대화</button></header>
      <div ref="box" class="msgs" role="log" aria-label="대화 내용" tabindex="0">
        <div v-for="(m, i) in msgs" :key="i" class="msg" :class="m.role">
          <span v-if="m.role === 'ai'" class="ai-ic"><Icon name="spark" :size="16" /></span>
          <div class="bubble-wrap">
            <div v-if="condText(m.cond)" class="cond"><Icon name="filter" :size="13" />찾은 조건 · {{ condText(m.cond) }}</div>
            <div class="bubble">{{ m.text }}</div>
            <div v-if="m.recs?.length" class="recs">
              <RouterLink v-for="(r, j) in m.recs" :key="r.restaurantId" :to="`/restaurants/${r.restaurantId}`" class="rec-card">
                <span class="no">{{ j + 1 }}</span><Thumb :src="r.thumbnailUrl" :category="r.categoryName" :icon="24" class="th" />
                <span class="info"><span class="nm"><b>{{ r.name }}</b><ScoreBadge :grade="gradeOf(r)" small /></span><small>{{ r.reason }}</small></span>
                <strong class="num">{{ scoreText(r) }}</strong>
              </RouterLink>
            </div>
          </div>
        </div>
        <div v-if="sending" class="msg ai" role="status" aria-label="답변을 만들고 있어요"><span class="ai-ic"><Icon name="spark" :size="16" /></span><div class="bubble typing"><i /><i /><i /></div></div>
      </div>
      <footer>
        <div class="quick"><button v-for="q in quick" :key="q" type="button" class="chip" :disabled="sending" @click="send(q)">{{ q }}</button></div>
        <form class="inputrow" @submit.prevent="send()">
          <input v-model="input" class="input" placeholder="지역, 음식, 가격, 분위기를 말해 주세요" aria-label="챗봇에게 보낼 메시지" />
          <button class="send" aria-label="보내기" :disabled="!input.trim() || sending"><Icon name="send" :size="20" /></button>
        </form>
      </footer>
    </section>
    <section class="right">
      <KakaoMap ref="mapRef" :restaurants="recs" :labels="labels" :level="6" @ready="showOnMap" />
      <div v-if="recs.length" class="note"><Icon name="pin" :size="16" />추천 {{ recs.length }}곳을 지도에 표시했어요</div>
    </section>
  </div>
</template>

<style scoped>
.chat { display: grid; grid-template-columns: minmax(0, 53fr) minmax(0, 47fr); height: calc(100vh - var(--nav-h)); }
.left { display: flex; flex-direction: column; border-right: 1px solid var(--gray-200); min-height: 0; }
header { display: flex; align-items: center; gap: var(--s-3); padding: var(--s-4) var(--s-5); border-bottom: 1px solid var(--gray-200); }
.logo { width: 40px; height: 40px; border-radius: var(--r-md); background: var(--brand-50); color: var(--brand); display: flex; align-items: center; justify-content: center; flex: none; }
header h1 { font-size: var(--fs-head); letter-spacing: -0.02em; line-height: 1.4; }
header p { font-size: var(--fs-sub); color: var(--gray-600); }
.new { margin-left: auto; }
.msgs { flex: 1; overflow-y: auto; padding: var(--s-5); display: flex; flex-direction: column; gap: var(--s-4); scrollbar-width: thin; scrollbar-color: var(--gray-300) transparent; }
.msgs:focus-visible { outline-offset: -2px; }
.msg { display: flex; gap: var(--s-3); }
.msg.me { justify-content: flex-end; }
.ai-ic { width: 32px; height: 32px; border-radius: var(--r-sm); background: var(--brand-50); color: var(--brand); display: flex; align-items: center; justify-content: center; flex: none; }
.bubble-wrap { min-width: 0; max-width: 480px; }
.bubble { width: fit-content; padding: var(--s-3) var(--s-4); line-height: 1.6; border-radius: var(--r-xs) var(--r-lg) var(--r-lg) var(--r-lg); background: var(--gray-100); white-space: pre-wrap; }
.me .bubble { background: var(--ink); color: var(--white); border-radius: var(--r-lg) var(--r-lg) var(--r-xs) var(--r-lg); }
.cond { display: flex; align-items: center; gap: 6px; width: fit-content; margin-bottom: var(--s-2); font-size: var(--fs-sub); font-weight: 600; color: var(--gray-700); }
.cond svg { color: var(--brand); }
.recs { display: flex; flex-direction: column; gap: var(--s-2); margin-top: var(--s-2); width: 480px; max-width: 100%; }
.rec-card { display: flex; align-items: center; gap: var(--s-3); padding: var(--s-3); border-radius: var(--r-md); background: var(--white); border: 1px solid var(--gray-200); transition: border-color var(--fast), background var(--fast); }
.rec-card:hover { border-color: var(--gray-400); background: var(--gray-50); }
.no { width: 22px; height: 22px; border-radius: 50%; background: var(--ink); color: var(--white); font-size: var(--fs-badge); font-weight: 700; display: flex; align-items: center; justify-content: center; flex: none; }
.th { width: 56px; height: 56px; }
.info { flex: 1; min-width: 0; }
.nm { display: flex; gap: 6px; align-items: center; }
.info small { display: block; font-size: var(--fs-sub); color: var(--gray-600); }
.rec-card strong { font-size: var(--fs-score-md); font-weight: 800; color: var(--brand-strong); }
.typing { display: flex; gap: var(--s-1); align-items: center; height: 48px; }
.typing i { width: 6px; height: 6px; border-radius: 50%; background: var(--gray-500); animation: b 1s infinite; }
.typing i:nth-child(2) { animation-delay: 0.15s; } .typing i:nth-child(3) { animation-delay: 0.3s; }
@keyframes b { 50% { transform: translateY(-4px); opacity: 0.5; } }
footer { padding: var(--s-3) var(--s-5) var(--s-5); border-top: 1px solid var(--gray-200); }
.quick { display: flex; gap: 6px; margin: 0 -2px var(--s-3); padding: 2px; overflow-x: auto; scrollbar-width: none; }
.quick .chip:disabled { color: var(--gray-600); cursor: not-allowed; }
.inputrow { display: flex; gap: var(--s-2); }
.send { width: 48px; height: 48px; border-radius: var(--r-md); background: var(--brand-strong); color: var(--white); display: flex; align-items: center; justify-content: center; flex: none; transition: background var(--fast); }
.send:hover:not(:disabled) { background: var(--brand-hover); }
.send:disabled { background: var(--gray-100); color: var(--gray-500); cursor: not-allowed; }
.right { position: relative; }
.note { position: absolute; left: var(--s-4); top: var(--s-4); display: flex; gap: 6px; align-items: center; background: var(--white); border-radius: var(--r-md); padding: 10px var(--s-3); box-shadow: var(--sh-2); font-size: var(--fs-sub); font-weight: 600; }
.note svg { color: var(--brand); }
@media (max-width: 900px) { .chat { grid-template-columns: minmax(0, 1fr); } .right { display: none; } }
@media (prefers-reduced-motion: reduce) { .typing i { animation: none; } }
</style>
