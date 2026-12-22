<script setup>
defineProps({ title: String, sub: String })
</script>
<template>
  <div class="shell">
    <div class="bg" />
    <div class="box">
      <div class="logo"><span class="mark"><span class="grain" /></span><b>밥풀</b><em>POOL</em></div>
      <h1>{{ title }}</h1>
      <p class="sub">{{ sub }}</p>
      <slot />
    </div>
  </div>
</template>
<style scoped>
.shell { position: relative; min-height: calc(100vh - var(--nav-h)); display: flex; align-items: center; justify-content: center; padding: 40px 20px; overflow: hidden; background: var(--gray-50); }
.bg { position: absolute; inset: 0; opacity: .5;
  background-image: repeating-linear-gradient(90deg, transparent 0 218px, #fff 218px 226px, transparent 226px 240px), repeating-linear-gradient(0deg, transparent 0 168px, #fff 168px 176px, transparent 176px 190px),
  radial-gradient(ellipse 500px 300px at 80% 20%, #e1eed8 60%, transparent 61%), radial-gradient(ellipse 700px 200px at 30% 100%, #d6e8f5 60%, transparent 61%); background-color: #f1f0ec; }
.box { position: relative; width: 440px; background: #fff; border-radius: var(--r-xl); box-shadow: var(--sh-3); padding: 36px; }
.logo { display: flex; align-items: center; justify-content: center; gap: 7px; }
.mark { width: 34px; height: 34px; border-radius: 11px; background: var(--brand); display: flex; align-items: center; justify-content: center; }
.grain { width: 12px; height: 17px; border-radius: 50%; background: #fff; }
.logo b { font-size: 22px; font-weight: 900; } .logo em { font-style: normal; font-size: 12px; font-weight: 800; color: var(--brand); margin-top: 4px; }
h1 { text-align: center; font-size: 24px; font-weight: 900; letter-spacing: -0.03em; margin-top: 18px; }
.sub { text-align: center; font-size: 14px; color: var(--gray-600); margin: 6px 0 26px; }
</style>
