<script setup>
// 08 AI 챗봇 — AI02 대화 · 추천 가게를 오른쪽 지도에 번호 핀으로 표시
import { ref, nextTick, computed } from 'vue'
import Icon from '@/components/Icon.vue'
import KakaoMap from '@/components/KakaoMap.vue'
import ScoreBadge from '@/components/ScoreBadge.vue'
import { aiApi } from '@/api'
import { gradeOf, scoreText } from '@/utils/score'
import { tone } from '@/utils/format'

const msgs = ref([{ role: 'ai', text: '안녕하세요! 지역, 음식, 가격, 분위기를 말해 주시면 밥풀 점수가 높은 곳으로 골라 드릴게요.', recs: [] }])
const input = ref(''); const sending = ref(false); const sessionId = ref(null)
const box = ref(null); const mapRef = ref(null)
const recs = computed(() => [...msgs.value].reverse().find((m) => m.recs?.length)?.recs || [])
const labels = computed(() => Object.fromEntries(recs.value.map((r, i) => [r.restaurantId, `${i + 1} ${r.name.split(' ')[0]}`])))
const quick = ['강남역 혼밥하기 좋은 일식', '마포 데이트하기 좋은 양식', '종로 가성비 한식']

async function send(text = input.value) {
  if (!text.trim() || sending.value) return
  msgs.value.push({ role: 'me', text }); input.value = ''; sending.value = true
  scroll()
  try {
    const res = await aiApi.chat({ sessionId: sessionId.value, message: text })
    sessionId.value = res.sessionId
    msgs.value.push({ role: 'ai', text: res.answer, recs: res.recommendations || [], cond: res.conditions })
    const first = res.recommendations?.[0]
    if (first) mapRef.value?.panTo(first.lat, first.lng, 5)
  } catch (e) {
    msgs.value.push({ role: 'ai', text: e.code === 'NOT_IMPLEMENTED' ? '챗봇 API(AI02)가 아직 준비 중이에요.' : e.message || '잠시 후 다시 시도해 주세요.', recs: [] })
  } finally { sending.value = false; scroll() }
}
// AI가 질문에서 뽑은 조건 → "강남구 · 일식 · ₩₩ 이하" (빈 값은 빼고 이어 붙인다)
function condText(c) {
  if (!c) return ''
  const price = c.maxPrice ? '₩'.repeat(c.maxPrice) + ' 이하' : ''
  return [c.district, c.category, price].filter(Boolean).join(' · ')
}

function scroll() { nextTick(() => box.value && (box.value.scrollTop = box.value.scrollHeight)) }
</script>

<template>
  <div class="chat">
    <section class="left">
      <header><span class="logo"><Icon name="spark" :size="20" /></span><div><b>밥풀 AI</b><p>우리 DB의 신뢰 점수만 근거로 추천해요</p></div></header>
      <div ref="box" class="msgs">
        <div v-for="(m, i) in msgs" :key="i" class="msg" :class="m.role">
          <span v-if="m.role === 'ai'" class="ai-ic"><Icon name="spark" :size="16" /></span>
          <div class="bubble-wrap">
            <div v-if="condText(m.cond)" class="cond"><Icon name="filter" :size="13" />찾은 조건 · {{ condText(m.cond) }}</div> <!-- 깔떄기 아이콘 -->
            <div class="bubble">{{ m.text }}</div>
            <div v-if="m.recs?.length" class="recs">
              <RouterLink v-for="(r, j) in m.recs" :key="r.restaurantId" :to="`/restaurants/${r.restaurantId}`" class="rec">
                <span class="no">{{ j + 1 }}</span><span class="th" :style="{ background: tone(r.restaurantId) }" />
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
          <button class="send" :disabled="!input.trim() || sending"><Icon name="send" :size="20" /></button>
        </form>
      </footer>
    </section>
    <section class="right">
      <KakaoMap ref="mapRef" :restaurants="recs" :labels="labels" :level="6" />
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
.th { width: 48px; height: 48px; border-radius: 10px; flex: none; }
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
