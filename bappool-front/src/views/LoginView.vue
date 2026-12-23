<script setup>
// 10 로그인 — U02
import { ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import Icon from '@/components/Icon.vue'
import AuthShell from './AuthShell.vue'
import { useAuthStore } from '@/stores/auth'
import { useToast } from '@/stores/toast'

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
      <div><label class="label" for="email">이메일</label><div class="iw"><Icon name="mail" :size="18" /><input id="email" v-model="email" :aria-invalid="!!error" class="input" type="email" placeholder="you@bappool.com" autocomplete="email" /></div></div>
      <div><label class="label" for="password">비밀번호</label><div class="iw"><Icon name="lock" :size="18" /><input id="password" v-model="password" :aria-invalid="!!error" class="input" type="password" placeholder="비밀번호 입력" autocomplete="current-password" /></div></div>
      <p v-if="error" class="help error" role="alert">{{ error }}</p>
      <button class="btn btn-primary btn-lg btn-block" :disabled="loading">{{ loading ? '로그인 중…' : '로그인' }}</button>
    </form>
    <p class="foot">아직 회원이 아니신가요? <RouterLink to="/signup">회원가입</RouterLink></p>
    <button class="btn btn-gray btn-sm btn-block demo" type="button" @click="fillDemo"><Icon name="info" :size="16" />시연 계정으로 채우기</button>
  </AuthShell>
</template>

<style scoped>
.iw { position: relative; }
.iw svg { position: absolute; left: var(--s-4); top: 15px; color: var(--gray-500); pointer-events: none; }
.iw .input { padding-left: 44px; }
.fields .help { margin: 0; }
.foot a { display: inline-block; padding: var(--s-1); color: var(--brand-strong); font-weight: 700; }
.foot a:hover { text-decoration: underline; text-underline-offset: 3px; }
.demo { margin-top: var(--s-3); }
</style>
