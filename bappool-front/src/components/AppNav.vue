<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import TrustLevel from './TrustLevel.vue'

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()
const menus = [
  { to: '/', label: '홈', match: (p) => p === '/' },
  { to: '/restaurants', label: '음식점 목록', match: (p) => p.startsWith('/restaurants') || p.startsWith('/reviews') },
  { to: '/chat', label: 'AI 챗봇', match: (p) => p.startsWith('/chat') },
]
const path = computed(() => route.path)
</script>

<template>
  <header class="nav">
    <RouterLink to="/" class="logo">
      <span class="mark"><span class="grain" /></span>
      <b>밥풀</b><em>POOL</em>
    </RouterLink>
    <nav class="menus">
      <RouterLink v-for="m in menus" :key="m.to" :to="m.to" class="menu" :class="{ on: m.match(path) }">{{ m.label }}</RouterLink>
    </nav>
    <div class="right">
      <template v-if="auth.me">
        <RouterLink to="/me" class="me" :class="{ on: path === '/me' }">
          <span class="avatar">{{ auth.me.nickname?.[0] }}</span>
          <span class="nick">{{ auth.me.nickname }}</span>
          <TrustLevel :level="auth.me.trustLevel" />
        </RouterLink>
      </template>
      <template v-else>
        <RouterLink :to="{ name: 'login', query: { redirect: route.fullPath } }" class="link">로그인</RouterLink>
        <button class="btn btn-gray btn-sm" @click="router.push('/signup')">회원가입</button>
      </template>
    </div>
  </header>
</template>

<style scoped>
.nav { position: fixed; inset: 0 0 auto 0; height: var(--nav-h); z-index: 50; display: flex; align-items: center; gap: 44px; padding: 0 28px;
  background: rgba(255,255,255,.92); backdrop-filter: saturate(180%) blur(12px); border-bottom: 1px solid var(--gray-100); }
.logo { display: flex; align-items: center; gap: 7px; }
.mark { width: 32px; height: 32px; border-radius: 10px; background: var(--brand); display: flex; align-items: center; justify-content: center; }
.grain { width: 11px; height: 16px; border-radius: 50%; background: #fff; }
.logo b { font-size: 20px; font-weight: 900; letter-spacing: -0.04em; }
.logo em { font-style: normal; font-size: 12px; font-weight: 800; color: var(--brand); margin-top: 3px; }
.menus { display: flex; gap: 6px; }
.menu { position: relative; padding: 8px 14px; border-radius: 10px; font-size: 15px; font-weight: 600; color: var(--gray-600); transition: color .15s, background .15s; }
.menu:hover { background: var(--gray-50); color: var(--ink); }
.menu.on { color: var(--ink); font-weight: 800; }
.menu.on::after { content: ''; position: absolute; left: 50%; bottom: -12px; width: 20px; height: 3px; border-radius: 2px; background: var(--brand); transform: translateX(-50%); }
.right { margin-left: auto; display: flex; align-items: center; gap: 14px; }
.link { font-size: 14px; font-weight: 600; color: var(--gray-600); }
.me { display: flex; align-items: center; gap: 8px; padding: 5px 10px 5px 5px; border-radius: 14px; transition: background .15s; }
.me:hover, .me.on { background: var(--gray-50); }
.avatar { width: 32px; height: 32px; border-radius: 50%; background: var(--brand-50); color: var(--brand); font-weight: 800; display: flex; align-items: center; justify-content: center; font-size: 14px; }
.nick { font-size: 14px; font-weight: 700; }
</style>
