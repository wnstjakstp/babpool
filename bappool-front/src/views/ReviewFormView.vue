<script setup>
// 07 후기 작성·수정 — F01 사진 업로드 → R02 작성 / R04 수정
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import Icon from '@/components/Icon.vue'
import Thumb from '@/components/Thumb.vue'
import StarRating from '@/components/StarRating.vue'
import { restaurantApi, reviewApi, uploadApi } from '@/api'
import { useAuthStore } from '@/stores/auth'
import { useToast } from '@/stores/toast'
import { today } from '@/utils/format'

const route = useRoute(); const router = useRouter()
const auth = useAuthStore(); const toast = useToast()
const editId = route.params.reviewId ? Number(route.params.reviewId) : null
const restaurantId = ref(route.params.id ? Number(route.params.id) : null)
const rest = ref(null)
const f = reactive({ rating: 0, taste: 0, service: 0, mood: 0, valueForMoney: 0, content: '', visitDate: today(), imageUrls: [] })
const errors = ref({}); const saving = ref(false); const uploading = ref(false)
const fileInput = ref(null)
const weight = computed(() => (0.2 + (1.8 * (auth.me?.trustScore || 0)) / 100).toFixed(2))

function validate() {
  const e = {}
  if (!f.rating) e.rating = '종합 별점을 골라 주세요'
  if (f.content.trim().length < 20) e.content = '후기는 20자 이상 써 주세요'
  if (f.content.length > 1000) e.content = '1000자까지 쓸 수 있어요'
  if (!f.visitDate || f.visitDate > today()) e.visitDate = '오늘 이전 날짜를 골라 주세요'
  errors.value = e
  return !Object.keys(e).length
}
async function onFiles(ev) {
  const files = [...ev.target.files].slice(0, 5 - f.imageUrls.length)
  uploading.value = true
  try {
    for (const file of files) {
      if (file.size > 5 * 1024 * 1024) { toast.show('사진은 5MB 이하만 올릴 수 있어요', 'error'); continue }
      const { url } = await uploadApi.image(file) // 먼저 올리고 URL을 받는다
      f.imageUrls.push(url)
    }
  } catch (e) { toast.show(e.message, 'error') } finally { uploading.value = false; ev.target.value = '' }
}
async function submit() {
  if (!validate()) return
  saving.value = true
  const body = { ...f, taste: f.taste || null, service: f.service || null, mood: f.mood || null, valueForMoney: f.valueForMoney || null }
  try {
    if (editId) { await reviewApi.update(editId, body); toast.show('후기를 고쳤어요') }
    else {
      const res = await reviewApi.create(restaurantId.value, body)
      toast.show(res.replacedPrevious ? '새 후기로 바꿨어요. 이전 후기는 점수에서 빠져요' : `등록했어요! 밥풀 점수 ${Number(res.newWeightedScore).toFixed(2)}`)
    }
    router.replace(`/restaurants/${restaurantId.value}`)
  } catch (e) {
    errors.value = e.fieldErrors || {}
    toast.show(e.message || '저장하지 못했어요', 'error')
  } finally { saving.value = false }
}
onMounted(async () => {
  if (editId) {
    const v = await reviewApi.get(editId)
    restaurantId.value = v.restaurantId
    Object.assign(f, { rating: +v.rating, taste: +v.taste || 0, service: +v.service || 0, mood: +v.mood || 0, valueForMoney: +v.valueForMoney || 0, content: v.content, visitDate: v.visitDate, imageUrls: v.imageUrls || [] })
  }
  rest.value = await restaurantApi.detail(restaurantId.value)
})
</script>

<template>
  <div class="page-gray">
    <div class="wrap">
      <form class="card form" @submit.prevent="submit">
        <div class="head">
          <Thumb :src="rest?.thumbnailUrl" :category="rest?.categoryName" :icon="24" class="th" />
          <div><span class="muted">{{ editId ? '후기 수정' : '후기 쓰기' }}</span><h1>{{ rest?.name || '불러오는 중…' }}</h1></div>
          <span class="mytrust"><Icon name="shield" :size="14" />내 후기는 {{ weight }}배로 반영돼요</span>
        </div>

        <h2 class="label big">이 집, 몇 점인가요? <i>*</i></h2>
        <div class="main-star"><StarRating v-model="f.rating" label="종합 별점" :readonly="false" :size="42" /><b>{{ f.rating ? f.rating.toFixed(1) : '0.0' }}</b><span class="muted">0.5점 단위</span></div>
        <p v-if="errors.rating" class="help error" role="alert">{{ errors.rating }}</p>

        <div class="subs">
          <div v-for="[k, label] in [['taste', '맛'], ['service', '서비스'], ['mood', '분위기'], ['valueForMoney', '가성비']]" :key="k" class="sub">
            <span>{{ label }} <small>선택</small></span><StarRating v-model="f[k]" :label="`${label} 별점`" :readonly="false" :size="20" />
          </div>
        </div>

        <div class="date-row">
          <div><label class="label" for="visitDate">방문일 <i>*</i></label><input id="visitDate" v-model="f.visitDate" :aria-invalid="!!errors.visitDate" type="date" class="input" :max="today()" :class="{ error: errors.visitDate }" /></div>
          <p class="help">1년 지난 방문은 가중치가 조금 줄어요</p>
        </div>
        <p v-if="errors.visitDate" class="help error" role="alert">{{ errors.visitDate }}</p>

        <label class="label ct" for="content">후기 <i>*</i></label>
        <div class="ta"><textarea id="content" v-model="f.content" :aria-invalid="!!errors.content" class="input" rows="4" maxlength="1000" :class="{ error: errors.content }" placeholder="맛, 양, 분위기, 웨이팅 등 다른 사람에게 도움이 될 이야기를 남겨 주세요 (20자 이상)" /><span>{{ f.content.length }} / 1000</span></div>
        <p v-if="errors.content" class="help error" role="alert">{{ errors.content }}</p>

        <div class="photos">
          <div v-for="(u, i) in f.imageUrls" :key="u" class="ph"><img :src="u" :alt="`첨부 사진 ${i + 1}`" /><button type="button" :aria-label="`첨부 사진 ${i + 1} 지우기`" @click="f.imageUrls.splice(i, 1)"><Icon name="x" :size="14" /></button></div>
          <button v-if="f.imageUrls.length < 5" type="button" class="add" aria-label="사진 추가" :disabled="uploading" @click="fileInput.click()"><Icon name="photo" :size="20" />{{ uploading ? '올리는 중' : `${f.imageUrls.length}/5` }}</button>
          <input ref="fileInput" type="file" accept="image/jpeg,image/png,image/webp" multiple hidden @change="onFiles" />
          <p class="tip">자세한 글과 사진은 신뢰도를 올려요.<br />신뢰도가 높을수록 내 후기가 점수에 더 크게 반영돼요.</p>
        </div>

        <div class="acts">
          <button type="button" class="btn btn-gray btn-lg cancel" @click="router.back()">취소</button>
          <button type="submit" class="btn btn-primary btn-lg save" :disabled="saving">{{ saving ? '저장 중…' : editId ? '수정하기' : '등록하기' }}</button>
        </div>
      </form>
    </div>
  </div>
</template>

<style scoped>
.wrap { max-width: 720px; margin: 0 auto; padding: var(--s-6) var(--s-4) var(--s-7); }
.form { padding: var(--s-5) var(--s-6); }
.head { display: flex; align-items: center; gap: var(--s-3); padding-bottom: var(--s-5); margin-bottom: var(--s-5); border-bottom: 1px solid var(--gray-200); }
.th { width: 56px; height: 56px; }
.head .muted { font-size: var(--fs-sub); }
.head h1 { font-size: 20px; }
.mytrust { margin-left: auto; display: flex; gap: 6px; align-items: center; font-size: var(--fs-sub); font-weight: 600; color: var(--gray-700); background: var(--gray-100); border-radius: var(--r-sm); padding: 6px 10px; }
.mytrust svg { color: var(--brand); }
.label i { color: var(--brand-strong); font-style: normal; }
.label.big { font-size: var(--fs-body); color: var(--ink); }
.main-star { display: flex; align-items: center; gap: var(--s-3); }
.main-star b { font-size: 26px; font-weight: 800; font-variant-numeric: tabular-nums; }
.main-star .muted { font-size: var(--fs-sub); }
.subs { display: grid; grid-template-columns: 1fr 1fr; gap: var(--s-3) var(--s-6); margin-top: var(--s-4); padding: var(--s-4); border-radius: var(--r-md); background: var(--gray-50); }
.sub { display: flex; justify-content: space-between; align-items: center; font-size: var(--fs-sub); font-weight: 600; color: var(--gray-800); }
.sub small { font-size: var(--fs-badge); color: var(--gray-600); font-weight: 500; }
.date-row { display: flex; align-items: flex-end; gap: var(--s-4); margin-top: var(--s-5); }
.date-row > div { width: 230px; }
.date-row .help { padding-bottom: 14px; }
.ct { margin-top: var(--s-5); }
.ta { position: relative; }
.ta textarea { padding-bottom: var(--s-6); }
.ta span { position: absolute; right: var(--s-4); bottom: 10px; font-size: var(--fs-badge); color: var(--gray-600); font-variant-numeric: tabular-nums; }
.photos { display: flex; align-items: center; flex-wrap: wrap; gap: var(--s-2); margin-top: var(--s-4); }
.ph { position: relative; width: 72px; height: 72px; }
.ph img { width: 100%; height: 100%; object-fit: cover; border-radius: var(--r-md); }
.ph button { position: absolute; right: -6px; top: -6px; width: 24px; height: 24px; border-radius: 50%; background: var(--ink); color: var(--white); display: flex; align-items: center; justify-content: center; }
.add { width: 72px; height: 72px; border-radius: var(--r-md); border: 1px dashed var(--gray-400); display: flex; flex-direction: column; align-items: center; justify-content: center; gap: 2px; font-size: var(--fs-badge); color: var(--gray-600); transition: background var(--fast), border-color var(--fast); }
.add:hover:not(:disabled) { background: var(--gray-50); border-color: var(--gray-600); }
.tip { margin-left: var(--s-2); font-size: var(--fs-sub); color: var(--gray-600); line-height: 1.6; }
.acts { display: flex; gap: var(--s-2); margin-top: var(--s-5); }
.cancel { flex: 1; } .save { flex: 2; }
@media (max-width: 640px) { .form { padding: var(--s-4); } .subs { grid-template-columns: 1fr; } .mytrust { display: none; } }
</style>
