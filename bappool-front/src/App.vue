<script setup>
import { onMounted } from 'vue'
import AppNav from '@/components/AppNav.vue'
import ToastHost from '@/components/ToastHost.vue'
import { useAuthStore } from '@/stores/auth'

const auth = useAuthStore()
onMounted(() => auth.fetchMe()) // 새로고침해도 세션이 살아 있으면 로그인 상태 복구
</script>

<template>
  <AppNav />
  <main class="app-main"><RouterView /></main>
  <ToastHost />
</template>

<style scoped>
.app-main { padding-top: var(--nav-h); min-height: 100vh; }
</style>
