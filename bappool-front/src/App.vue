<script setup>
import AppNav from '@/components/AppNav.vue'
import ToastHost from '@/components/ToastHost.vue'
// 로그인 상태 복구(GET /auth/me)는 router/index.js의 beforeEach가 첫 화면에서 한 번만 한다
</script>

<template>
  <AppNav />
  <main class="app-main"><RouterView /></main>
  <ToastHost />
</template>

<style scoped>
.app-main { padding-top: var(--nav-h); min-height: 100vh; }
</style>
