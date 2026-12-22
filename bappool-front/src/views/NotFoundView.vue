<script setup>
import EmptyState from '@/components/EmptyState.vue'
</script>
<template>
  <div class="page"><EmptyState icon="info" title="페이지를 찾을 수 없어요" desc="주소가 바뀌었거나 없는 페이지예요."><RouterLink to="/" class="btn btn-primary btn-sm">홈으로</RouterLink></EmptyState></div>
</template>
