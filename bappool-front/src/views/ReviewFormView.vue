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
          <div><span class="muted">{{ editId ? '후기 수정' : '후기 쓰기' }}</span><b>{{ rest?.name || '...' }}</b></div>
          <span class="mytrust"><Icon name="shield" :size="14" />내 신뢰도 {{ auth.me?.trustScore }} · 가중치 {{ weight }}</span>
        </div>

        <label class="label big">이 집, 몇 점인가요? <i>*</i></label>
        <div class="main-star"><StarRating v-model="f.rating" :readonly="false" :size="42" /><b>{{ f.rating ? f.rating.toFixed(1) : '0.0' }}</b><span class="muted">0.5점 단위</span></div>
        <p v-if="errors.rating" class="help error">{{ errors.rating }}</p>

        <div class="subs">
          <div v-for="[k, label] in [['taste', '맛'], ['service', '서비스'], ['mood', '분위기'], ['valueForMoney', '가성비']]" :key="k" class="sub">
            <span>{{ label }} <small>선택</small></span><StarRating v-model="f[k]" :readonly="false" :size="20" />
          </div>
        </div>

        <div class="date-row">
          <div><label class="label">방문일 <i>*</i></label><input v-model="f.visitDate" type="date" class="input" :max="today()" :class="{ error: errors.visitDate }" /></div>
          <p class="help">1년 지난 방문은 가중치가 조금 줄어요</p>
        </div>
        <p v-if="errors.visitDate" class="help error">{{ errors.visitDate }}</p>

        <label class="label" style="margin-top:18px">후기 <i>*</i></label>
        <div class="ta"><textarea v-model="f.content" class="input" rows="4" maxlength="1000" :class="{ error: errors.content }" placeholder="맛, 양, 분위기, 웨이팅 등 다른 사람에게 도움이 될 이야기를 남겨 주세요 (20자 이상)" /><span>{{ f.content.length }} / 1000</span></div>
        <p v-if="errors.content" class="help error">{{ errors.content }}</p>

        <div class="photos">
          <div v-for="(u, i) in f.imageUrls" :key="u" class="ph"><img :src="u" alt="" /><button type="button" @click="f.imageUrls.splice(i, 1)"><Icon name="x" :size="14" /></button></div>
          <button v-if="f.imageUrls.length < 5" type="button" class="add" :disabled="uploading" @click="fileInput.click()"><Icon name="photo" :size="20" />{{ uploading ? '올리는 중' : `${f.imageUrls.length}/5` }}</button>
          <input ref="fileInput" type="file" accept="image/jpeg,image/png,image/webp" multiple hidden @change="onFiles" />
          <p class="tip">자세한 글과 사진은 신뢰도를 올려요.<br />신뢰도가 높을수록 내 후기가 점수에 더 크게 반영돼요.</p>
        </div>

        <div class="acts">
          <button type="button" class="btn btn-gray" style="flex:1" @click="router.back()">취소</button>
          <button type="submit" class="btn btn-primary" style="flex:2" :disabled="saving">{{ saving ? '저장 중…' : editId ? '수정하기' : '등록하기' }}</button>
        </div>
      </form>
    </div>
  </div>
</template>

<style scoped>
.wrap { max-width: 720px; margin: 0 auto; padding: 32px 20px 80px; }
.form { padding: 26px 30px; }
.head { display: flex; align-items: center; gap: 12px; padding-bottom: 20px; margin-bottom: 20px; border-bottom: 1px solid var(--gray-100); }
.th { width: 56px; height: 56px; }
.head .muted { font-size: 13px; } .head b { display: block; font-size: 19px; font-weight: 900; }
.mytrust { margin-left: auto; display: flex; gap: 5px; align-items: center; font-size: 12px; font-weight: 700; color: var(--brand); background: var(--brand-50); border-radius: 8px; padding: 6px 10px; }
.label i { color: var(--brand); font-style: normal; }
.label.big { font-size: 15px; color: var(--ink); }
.main-star { display: flex; align-items: center; gap: 14px; }
.main-star b { font-size: 26px; } .main-star .muted { font-size: 13px; }
.subs { display: grid; grid-template-columns: 1fr 1fr; gap: 10px 30px; margin-top: 14px; padding: 14px 16px; border-radius: 14px; background: var(--gray-50); }
.sub { display: flex; justify-content: space-between; align-items: center; font-size: 14px; font-weight: 600; color: var(--gray-600); }
.sub small { color: var(--gray-400); font-weight: 500; }
.date-row { display: flex; align-items: flex-end; gap: 14px; margin-top: 18px; }
.date-row > div { width: 230px; } .date-row .help { padding-bottom: 16px; }
.ta { position: relative; } .ta span { position: absolute; right: 12px; bottom: 10px; font-size: 12px; color: var(--gray-400); }
.photos { display: flex; align-items: center; gap: 8px; margin-top: 14px; }
.ph { position: relative; width: 72px; height: 72px; } .ph img { width: 100%; height: 100%; object-fit: cover; border-radius: 12px; }
.ph button { position: absolute; right: -6px; top: -6px; width: 22px; height: 22px; border-radius: 50%; background: var(--ink); color: #fff; display: flex; align-items: center; justify-content: center; }
.add { width: 72px; height: 72px; border-radius: 12px; border: 1.5px dashed var(--gray-300); display: flex; flex-direction: column; align-items: center; justify-content: center; gap: 2px; font-size: 11px; color: var(--gray-500); }
.tip { margin-left: 8px; font-size: 12px; color: var(--gray-500); line-height: 1.6; }
.acts { display: flex; gap: 8px; margin-top: 24px; }
</style>
