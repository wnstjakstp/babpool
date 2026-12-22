<script setup>
// R08 후기 신고. 사유 코드(AD 등)는 백엔드 값 그대로 보내고 화면에는 한국어로 보여준다.
import { ref } from 'vue'
import BaseModal from './BaseModal.vue'
defineProps({ busy: Boolean })
const emit = defineEmits(['close', 'submit'])
const REASONS = [['AD', '광고·홍보 글이에요'], ['ABUSE', '욕설이나 비방이 있어요'], ['FALSE_INFO', '사실과 다른 내용이에요'], ['ETC', '다른 이유가 있어요']]
const reason = ref('AD'); const detail = ref('')
</script>
<template>
  <BaseModal title="후기 신고" @close="emit('close')">
    <form @submit.prevent="emit('submit', { reason, detail: detail.trim() })">
      <p class="muted desc">신고 3건이 모이면 후기가 자동으로 숨겨져요.</p>
      <fieldset>
        <legend class="label">신고 사유</legend>
        <label v-for="[code, text] in REASONS" :key="code" class="opt" :class="{ on: reason === code }"><input v-model="reason" type="radio" name="reason" :value="code" />{{ text }}</label>
      </fieldset>
      <label class="label" for="report-detail">자세한 내용 (선택)</label>
      <textarea id="report-detail" v-model="detail" class="input" rows="2" maxlength="200" />
      <div class="acts"><button type="button" class="btn btn-gray" @click="emit('close')">취소</button><button class="btn btn-primary" :disabled="busy">{{ busy ? '접수 중…' : '신고하기' }}</button></div>
    </form>
  </BaseModal>
</template>
<style scoped>
.desc { font-size: var(--fs-sub); }
fieldset { border: 0; margin: var(--s-5) 0; padding: 0; display: flex; flex-direction: column; gap: var(--s-2); }
legend { padding: 0; }
.opt { display: flex; align-items: center; gap: var(--s-3); height: 48px; padding: 0 var(--s-4); border-radius: var(--r-md); border: 1px solid var(--gray-200); cursor: pointer; transition: background var(--fast), border-color var(--fast); }
.opt:hover { background: var(--gray-50); }
.opt.on { background: var(--brand-50); border-color: var(--brand-strong); font-weight: 600; }
.opt input { accent-color: var(--brand-strong); width: 18px; height: 18px; margin: 0; }
.acts { display: grid; grid-template-columns: 1fr 2fr; gap: var(--s-2); margin-top: var(--s-5); }
</style>
