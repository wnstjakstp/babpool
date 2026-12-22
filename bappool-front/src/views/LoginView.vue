<script setup>
// 10 로그인 — U02
import { ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import Icon from '@/components/Icon.vue'
import AuthShell from './AuthShell.vue'
import { useAuthStore } from '@/stores/auth'
import { useToast } from '@/stores/toast'
import { USE_MOCK } from '@/api/http'

const route = useRoute(); const router = useRouter()
const auth = useAuthStore(); const toast = useToast()
const email = ref(''); const password = ref(''); const error = ref(''); const loading = ref(false)

async function submit() {
  error.value = ''
  if (!email.value || !password.value) return (error.value = '이메일과 비밀번호를 입력해 주세요')
  loading.value = true
  try {
    await auth.login(email.value, password.value)
    toast.show(`${auth.me.nickname}님, 반가워요!`)
    router.replace(route.query.redirect || '/')
  } catch (e) { error.value = e.message || '로그인하지 못했어요' } finally { loading.value = false }
}
const fillDemo = () => { email.value = 'junseo@bappool.com'; password.value = 'pool1234' }
</script>

<template>
  <AuthShell title="다시 만나서 반가워요" sub="로그인하고 믿을 만한 후기를 남겨보세요">
    <form class="fields" @submit.prevent="submit">
      <div><label class="label">이메일</label><div class="iw"><Icon name="mail" :size="18" /><input v-model="email" class="input" type="email" placeholder="you@bappool.com" autocomplete="email" /></div></div>
      <div><label class="label">비밀번호</label><div class="iw"><Icon name="lock" :size="18" /><input v-model="password" class="input" type="password" placeholder="8자 이상" autocomplete="current-password" /></div></div>
      <p v-if="error" class="help error">{{ error }}</p>
      <button class="btn btn-primary btn-lg btn-block" :disabled="loading">{{ loading ? '로그인 중…' : '로그인' }}</button>
    </form>
    <p class="foot">아직 회원이 아니신가요? <RouterLink to="/signup">회원가입</RouterLink></p>
    <button class="demo" type="button" @click="fillDemo"><Icon name="info" :size="16" />시연 계정 채우기 · junseo@bappool.com / pool1234<span v-if="USE_MOCK"> (mock)</span></button>
  </AuthShell>
</template>

<style scoped>
.fields { display: flex; flex-direction: column; gap: 14px; }
.iw { position: relative; } .iw :deep(svg) { position: absolute; left: 16px; top: 17px; color: var(--gray-400); }
.iw .input { padding-left: 44px; }
.foot { text-align: center; font-size: 14px; color: var(--gray-600); margin-top: 18px; } .foot a { color: var(--brand); font-weight: 700; }
.demo { width: 100%; display: flex; align-items: center; justify-content: center; gap: 6px; margin-top: 18px; padding: 11px; border-radius: 12px; background: var(--gray-50); font-size: 12px; color: var(--gray-600); }
</style>
