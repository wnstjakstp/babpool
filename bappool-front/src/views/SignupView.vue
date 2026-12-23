<script setup>
// 11 회원가입 — U01 (서버 409 중복 오류를 해당 칸 아래에 표시)
import { reactive, ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import AuthShell from './AuthShell.vue'
import { authApi } from '@/api'
import { useAuthStore } from '@/stores/auth'
import { useToast } from '@/stores/toast'

const router = useRouter(); const auth = useAuthStore(); const toast = useToast()
const f = reactive({ email: '', nickname: '', password: '', password2: '' })
const err = ref({}); const loading = ref(false)
const pwOk = computed(() => /^(?=.*[A-Za-z])(?=.*\d).{8,20}$/.test(f.password))

async function submit() {
  const e = {}
  if (!/^\S+@\S+\.\S+$/.test(f.email)) e.email = '이메일 형식을 확인해 주세요'
  if (f.nickname.length < 2 || f.nickname.length > 12) e.nickname = '닉네임은 2~12자예요'
  if (!pwOk.value) e.password = '8~20자, 영문과 숫자를 섞어 주세요'
  if (f.password !== f.password2) e.password2 = '비밀번호가 서로 달라요'
  err.value = e
  if (Object.keys(e).length) return
  loading.value = true
  try {
    await authApi.signup({ email: f.email, nickname: f.nickname, password: f.password })
    await auth.login(f.email, f.password)
    toast.show('가입을 환영해요! Lv1 새싹부터 시작해요')
    router.replace('/')
  } catch (x) {
    if (x.code === 'DUPLICATE_EMAIL') err.value = { email: x.message }
    else if (x.code === 'DUPLICATE_NICKNAME') err.value = { nickname: x.message }
    else err.value = { ...(x.fieldErrors || {}), _: x.message }
  } finally { loading.value = false }
}
</script>

<template>
  <AuthShell title="밥풀 시작하기" sub="가입하면 Lv1 새싹부터 시작해요">
    <form class="fields" @submit.prevent="submit">
      <div><label class="label" for="email">이메일</label><input id="email" v-model="f.email" type="email" autocomplete="email" :aria-invalid="!!err.email" aria-describedby="email-help" class="input" :class="{ error: err.email }" placeholder="you@bappool.com" /><p v-if="err.email" id="email-help" class="help error" role="alert">{{ err.email }}</p></div>
      <div><label class="label" for="nickname">닉네임</label><input id="nickname" v-model="f.nickname" autocomplete="nickname" :aria-invalid="!!err.nickname" aria-describedby="nickname-help" class="input" :class="{ error: err.nickname }" placeholder="2~12자" /><p v-if="err.nickname" id="nickname-help" class="help error" role="alert">{{ err.nickname }}</p></div>
      <div><label class="label" for="password">비밀번호</label><input id="password" v-model="f.password" autocomplete="new-password" :aria-invalid="!!err.password" aria-describedby="password-help" type="password" class="input" :class="{ error: err.password }" placeholder="8~20자, 영문+숫자" />
        <p v-if="err.password" id="password-help" class="help error" role="alert">{{ err.password }}</p><p v-else-if="f.password && pwOk" id="password-help" class="help ok">안전한 비밀번호예요</p></div>
      <div><label class="label" for="password2">비밀번호 확인</label><input id="password2" v-model="f.password2" autocomplete="new-password" :aria-invalid="!!err.password2" aria-describedby="password2-help" type="password" class="input" :class="{ error: err.password2 }" placeholder="한 번 더 입력" /><p v-if="err.password2" id="password2-help" class="help error" role="alert">{{ err.password2 }}</p></div>
      <p v-if="err._" class="help error" role="alert">{{ err._ }}</p>
      <button class="btn btn-primary btn-lg btn-block" :disabled="loading">{{ loading ? '가입 중…' : '가입하기' }}</button>
    </form>
    <p class="foot">이미 계정이 있나요? <RouterLink to="/login">로그인</RouterLink></p>
  </AuthShell>
</template>

<style scoped>
.foot a { display: inline-block; padding: var(--s-1); color: var(--brand-strong); font-weight: 700; }
.foot a:hover { text-decoration: underline; text-underline-offset: 3px; }
</style>
