<script setup>
defineProps({ title: String, sub: String })
</script>
<template>
  <div class="shell">
    <div class="card box">
      <div class="logo" aria-hidden="true"><span class="mark"><span class="grain" /></span><b>밥풀</b><em>POOL</em></div>
      <h1>{{ title }}</h1>
      <p class="sub">{{ sub }}</p>
      <slot />
    </div>
  </div>
</template>
<style scoped>
.shell { min-height: calc(100vh - var(--nav-h)); display: flex; align-items: center; justify-content: center; padding: var(--s-6) var(--s-4); background: var(--gray-50); }
.box { width: 440px; max-width: 100%; padding: var(--s-6); }
.logo { display: flex; align-items: center; justify-content: center; gap: var(--s-2); }
.mark { width: 32px; height: 32px; border-radius: var(--r-sm); background: var(--brand); display: flex; align-items: center; justify-content: center; }
.grain { width: 11px; height: 16px; border-radius: 50%; background: var(--white); transform: rotate(18deg); }
.logo b { font-size: 20px; font-weight: 800; letter-spacing: -0.04em; }
.logo em { font-style: normal; font-size: var(--fs-badge); font-weight: 700; color: var(--gray-600); margin-top: 3px; }
h1 { text-align: center; margin-top: var(--s-5); }
.sub { text-align: center; color: var(--gray-600); margin: var(--s-1) 0 var(--s-5); }
/* 로그인·가입 화면이 같이 쓰는 폼 모양 */
:slotted(.fields) { display: flex; flex-direction: column; gap: var(--s-4); }
:slotted(.foot) { text-align: center; font-size: var(--fs-sub); color: var(--gray-600); margin-top: var(--s-4); }
</style>
