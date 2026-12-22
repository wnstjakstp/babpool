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
    <RouterLink to="/" class="logo" aria-label="밥풀 홈">
      <span class="mark"><span class="grain" /></span>
      <b>밥풀</b><em>POOL</em>
    </RouterLink>
    <nav class="menus" aria-label="주요 메뉴">
      <RouterLink v-for="m in menus" :key="m.to" :to="m.to" class="menu" :class="{ on: m.match(path) }" :aria-current="m.match(path) ? 'page' : undefined">{{ m.label }}</RouterLink>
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
        <button class="btn btn-gray btn-sm" type="button" @click="router.push('/signup')">회원가입</button>
      </template>
    </div>
  </header>
</template>

<style scoped>
.nav { position: fixed; inset: 0 0 auto 0; height: var(--nav-h); z-index: 50; display: flex; align-items: center; gap: var(--s-6); padding: 0 var(--s-5); background: var(--white); border-bottom: 1px solid var(--gray-200); }
.logo { display: flex; align-items: center; gap: var(--s-2); border-radius: var(--r-sm); }
.mark { width: 32px; height: 32px; border-radius: var(--r-sm); background: var(--brand); display: flex; align-items: center; justify-content: center; }
.grain { width: 11px; height: 16px; border-radius: 50%; background: var(--white); transform: rotate(18deg); }
.logo b { font-size: 20px; font-weight: 800; letter-spacing: -0.04em; }
.logo em { font-style: normal; font-size: var(--fs-badge); font-weight: 700; color: var(--gray-600); margin-top: 3px; }
.menus { display: flex; align-self: stretch; gap: var(--s-1); }
.menu { position: relative; display: flex; align-items: center; padding: 0 var(--s-3); font-weight: 600; color: var(--gray-600); transition: color var(--fast); }
.menu:hover { color: var(--ink); }
.menu.on { color: var(--ink); font-weight: 700; }
.menu.on::after { content: ''; position: absolute; left: var(--s-3); right: var(--s-3); bottom: -1px; height: 2px; background: var(--brand-strong); }
.menu:focus-visible { outline-offset: -4px; }
.right { margin-left: auto; display: flex; align-items: center; gap: var(--s-2); }
.link { display: flex; align-items: center; height: 40px; padding: 0 var(--s-3); border-radius: var(--r-md); font-size: var(--fs-sub); font-weight: 600; color: var(--gray-700); }
.link:hover { background: var(--gray-100); }
.me { display: flex; align-items: center; gap: var(--s-2); height: 48px; padding: 0 var(--s-3) 0 6px; border-radius: var(--r-md); transition: background var(--fast); }
.me:hover, .me.on { background: var(--gray-100); }
.me.on .avatar, .me:hover .avatar { background: var(--white); }
.nick { font-weight: 700; }
@media (max-width: 760px) { .nav { gap: var(--s-2); padding: 0 var(--s-3); } .logo em, .nick, .me :deep(.lv) { display: none; } .menu { padding: 0 var(--s-2); font-size: var(--fs-sub); } }
</style>
