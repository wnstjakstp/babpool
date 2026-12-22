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
      <header><span class="logo"><Icon name="spark" :size="20" /></span><div><b>밥풀 AI</b><p>우리 DB의 신뢰 점수만 근거로 추천해요</p></div>
        <button v-if="msgs.length > 1" type="button" class="btn btn-line btn-sm new" @click="chat.reset()">새 대화</button></header>
      <div ref="box" class="msgs">
        <div v-for="(m, i) in msgs" :key="i" class="msg" :class="m.role">
          <span v-if="m.role === 'ai'" class="ai-ic"><Icon name="spark" :size="16" /></span>
          <div class="bubble-wrap">
            <div v-if="condText(m.cond)" class="cond"><Icon name="filter" :size="13" />찾은 조건 · {{ condText(m.cond) }}</div> <!-- 깔떄기 아이콘 -->
            <div class="bubble">{{ m.text }}</div>
            <div v-if="m.recs?.length" class="recs">
              <RouterLink v-for="(r, j) in m.recs" :key="r.restaurantId" :to="`/restaurants/${r.restaurantId}`" class="rec">
                <span class="no">{{ j + 1 }}</span><Thumb :src="r.thumbnailUrl" :category="r.categoryName" :icon="24" class="th" />
                <span class="info"><span class="nm"><b>{{ r.name }}</b><ScoreBadge :grade="gradeOf(r)" small /></span><small>{{ r.reason }}</small></span>
                <strong>{{ scoreText(r) }}</strong>
              </RouterLink>
            </div>
          </div>
        </div>
        <div v-if="sending" class="msg ai"><span class="ai-ic"><Icon name="spark" :size="16" /></span><div class="bubble typing"><i /><i /><i /></div></div>
      </div>
      <footer>
        <div class="quick"><button v-for="q in quick" :key="q" class="chip" @click="send(q)">{{ q }}</button></div>
        <form class="inputrow" @submit.prevent="send()">
          <input v-model="input" class="input" placeholder="무엇이든 물어보세요" />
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
.chat { display: grid; grid-template-columns: 760px 1fr; height: calc(100vh - var(--nav-h)); }
.left { display: flex; flex-direction: column; border-right: 1px solid var(--gray-100); min-height: 0; }
header { display: flex; align-items: center; gap: 10px; padding: 20px 28px; }
.logo { width: 38px; height: 38px; border-radius: 12px; background: var(--brand); color: #fff; display: flex; align-items: center; justify-content: center; }
header b { font-size: 17px; } header p { font-size: 12px; color: var(--gray-600); }
.new { margin-left: auto; }
.msgs { flex: 1; overflow-y: auto; padding: 6px 28px 20px; display: flex; flex-direction: column; gap: 14px; }
.msg { display: flex; gap: 10px; }
.msg.me { justify-content: flex-end; }
.ai-ic { width: 32px; height: 32px; border-radius: 10px; background: var(--brand-50); color: var(--brand); display: flex; align-items: center; justify-content: center; flex: none; }
.bubble { max-width: 470px; padding: 12px 16px; font-size: 15px; line-height: 1.6; border-radius: 18px 18px 18px 4px; background: var(--gray-100); white-space: pre-wrap; }
.cond { display: inline-flex; align-items: center; gap: 5px; margin-bottom: 6px; padding: 4px 10px; border-radius: 999px; background: var(--brand-50); color: var(--brand); font-size: 12px; font-weight: 700; }
.me .bubble { background: var(--brand); color: #fff; border-radius: 18px 18px 4px 18px; }
.recs { display: flex; flex-direction: column; gap: 8px; margin-top: 8px; width: 470px; }
.rec { display: flex; align-items: center; gap: 12px; padding: 10px 12px; border-radius: 14px; background: #fff; box-shadow: inset 0 0 0 1px var(--gray-200); transition: box-shadow .15s; }
.rec:hover { box-shadow: inset 0 0 0 1.5px var(--brand); }
.no { width: 22px; height: 22px; border-radius: 50%; background: var(--ink); color: #fff; font-size: 12px; font-weight: 800; display: flex; align-items: center; justify-content: center; flex: none; }
.th { width: 56px; height: 56px; }
.info { flex: 1; min-width: 0; } .nm { display: flex; gap: 6px; align-items: center; font-size: 14px; }
.info small { display: block; font-size: 12px; color: var(--gray-600); margin-top: 2px; }
.rec strong { font-size: 17px; color: var(--brand); }
.typing { display: flex; gap: 4px; align-items: center; height: 46px; }
.typing i { width: 6px; height: 6px; border-radius: 50%; background: var(--gray-400); animation: b 1s infinite; }
.typing i:nth-child(2) { animation-delay: .15s } .typing i:nth-child(3) { animation-delay: .3s }
@keyframes b { 50% { transform: translateY(-4px); opacity: .5 } }
footer { padding: 12px 24px 20px; border-top: 1px solid var(--gray-100); }
.quick { display: flex; gap: 6px; margin-bottom: 10px; overflow-x: auto; } .quick .chip { height: 30px; font-size: 13px; }
.inputrow { display: flex; gap: 8px; }
.inputrow .input { background: var(--gray-100); border-color: transparent; }
.send { width: 52px; height: 52px; border-radius: 14px; background: var(--brand); color: #fff; display: flex; align-items: center; justify-content: center; flex: none; }
.send:disabled { opacity: .4; }
.right { position: relative; }
.note { position: absolute; left: 20px; top: 20px; display: flex; gap: 6px; align-items: center; background: #fff; border-radius: 12px; padding: 10px 14px; box-shadow: var(--sh-1); font-size: 13px; font-weight: 700; }
.note :deep(svg) { color: var(--brand); }
</style>
