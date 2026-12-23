import { defineStore } from 'pinia'
import { aiApi } from '@/api'

// 챗봇 대화를 화면 밖(스토어)에 보관해서, 상세에 갔다가 돌아와도 이어진다.
// sessionStorage에도 저장하므로 새로고침해도 남고, 브라우저 탭을 닫으면 사라진다.
const KEY = 'bappool-chat'
const HELLO = { role: 'ai', text: '안녕하세요! 지역, 음식, 가격, 분위기를 말해 주시면 밥풀 점수가 높은 곳으로 골라 드릴게요.', recs: [] }
const empty = () => ({ sessionId: null, msgs: [HELLO], owner: null })
function saved() {
  try {
    const s = JSON.parse(sessionStorage.getItem(KEY))
    return Array.isArray(s?.msgs) && s.msgs.length ? { ...empty(), ...s } : empty()
  } catch { return empty() }
}

export const useChatStore = defineStore('chat', {
  state: () => ({ ...saved(), sending: false, run: 0 }), // run: 대화를 새로 시작하면 올라간다
  actions: {
    save() {
      try { sessionStorage.setItem(KEY, JSON.stringify({ sessionId: this.sessionId, msgs: this.msgs, owner: this.owner })) } catch { /* 저장 공간이 없어도 대화는 계속된다 */ }
    },
    reset() {
      Object.assign(this, empty(), { sending: false, run: this.run + 1 })
      sessionStorage.removeItem(KEY)
    },
    // 로그아웃했거나 다른 사람이 로그인했으면 이전 대화를 보여주지 않는다. (비로그인 대화는 로그인해도 이어진다)
    sync(userId = null) {
      if (this.owner && this.owner !== userId) this.reset()
      this.owner = userId
    },
    async send(text) {
      const run = this.run
      this.msgs.push({ role: 'me', text }); this.sending = true; this.save()
      let msg
      try {
        const res = await this.ask(text)
        if (run !== this.run) return
        this.sessionId = res.sessionId
        msg = { role: 'ai', text: res.answer, recs: res.recommendations || [], cond: res.conditions }
      } catch (e) {
        msg = { role: 'ai', text: e.code === 'NOT_IMPLEMENTED' ? '챗봇 API(AI02)가 아직 준비 중이에요.' : e.message || '잠시 후 다시 시도해 주세요.', recs: [] }
      }
      if (run !== this.run) return
      this.msgs.push(msg); this.sending = false; this.save()
    },
    async ask(message) {
      try { return await aiApi.chat({ sessionId: this.sessionId, message }) } catch (e) {
        // 보관해 둔 대화방을 서버가 모르거나 내 것이 아니면 새 대화방으로 한 번만 다시 보낸다
        if (!this.sessionId || ![403, 404].includes(e.status)) throw e
        this.sessionId = null
        return aiApi.chat({ sessionId: null, message })
      }
    },
  },
})
