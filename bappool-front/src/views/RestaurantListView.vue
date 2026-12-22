<script setup>
// 04 음식점 목록 — S01 (구·카테고리·가격·명예만·검색·정렬·페이지)
import { ref, reactive, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import RestaurantCard from '@/components/RestaurantCard.vue'
import EmptyState from '@/components/EmptyState.vue'
import Icon from '@/components/Icon.vue'
import { metaApi, restaurantApi } from '@/api'
import { useAuthStore } from '@/stores/auth'
import { useToast } from '@/stores/toast'

const route = useRoute(); const router = useRouter()
const auth = useAuthStore(); const toast = useToast()
const districts = ref([]); const categories = ref([])
const q = reactive({ districtId: Number(route.query.districtId) || 1, categoryId: null, priceLevel: null, badge: null, q: '', sort: 'score', page: 0, size: 12 })
const data = ref(null); const loading = ref(false)
const keyword = ref('')

async function load() {
  loading.value = true
  try { data.value = await restaurantApi.list({ ...q, q: q.q || undefined, categoryId: q.categoryId || undefined, priceLevel: q.priceLevel || undefined, badge: q.badge || undefined }) }
  catch (e) { toast.show(e.message, 'error') } finally { loading.value = false }
}
watch(() => [q.districtId, q.categoryId, q.priceLevel, q.badge, q.sort], () => { q.page = 0; load() })
watch(() => q.page, load)
let t; watch(keyword, (v) => { clearTimeout(t); t = setTimeout(() => { q.q = v.trim(); q.page = 0; load() }, 300) })

async function fav(r) {
  if (!auth.me) return router.push({ name: 'login', query: { redirect: route.fullPath } })
  try {
    r.favorite ? await restaurantApi.unfavorite(r.restaurantId) : await restaurantApi.favorite(r.restaurantId)
    r.favorite = !r.favorite; toast.show(r.favorite ? '찜했어요' : '찜을 취소했어요')
  } catch (e) { toast.show(e.message, 'error') }
}
const dName = () => districts.value.find((d) => d.districtId === q.districtId)?.name || ''
onMounted(async () => { [districts.value, categories.value] = await Promise.all([metaApi.districts(), metaApi.categories()]); load() })
</script>

<template>
  <div class="page-gray">
    <div class="page">
      <div class="title-row">
        <div><h1>{{ dName() }} 맛집 <span v-if="data">{{ data.totalElements }}곳</span></h1><p class="muted">신뢰도로 가중한 밥풀 점수 순으로 보여드려요</p></div>
        <RouterLink to="/" class="btn btn-line btn-sm"><Icon name="map" :size="17" />지도로 보기</RouterLink>
      </div>

      <div class="filters">
        <select v-model.number="q.districtId" class="select dark"><option v-for="d in districts" :key="d.districtId" :value="d.districtId">{{ d.name }}</option></select>
        <select v-model="q.categoryId" class="select"><option :value="null">카테고리 전체</option><option v-for="c in categories" :key="c.categoryId" :value="c.categoryId">{{ c.name }}</option></select>
        <select v-model="q.priceLevel" class="select"><option :value="null">가격대 전체</option><option :value="1">₩ 1만원 이하</option><option :value="2">₩₩ 1~2만원</option><option :value="3">₩₩₩ 2~4만원</option><option :value="4">₩₩₩₩ 4만원 이상</option></select>
        <button class="chip" :class="{ on: q.badge === 'HONOR' }" @click="q.badge = q.badge === 'HONOR' ? null : 'HONOR'">POOL 명예만</button>
        <label class="search"><Icon name="search" :size="17" /><input v-model="keyword" placeholder="가게 이름 검색" /></label>
        <select v-model="q.sort" class="select plain"><option value="score">밥풀 점수순</option><option value="reviews">후기 많은 순</option><option value="latest">최신 등록순</option></select>
      </div>

      <div v-if="loading && !data" class="grid"><div v-for="i in 8" :key="i" class="skeleton" style="height:290px;border-radius:20px" /></div>
      <EmptyState v-else-if="data && !data.content.length" title="조건에 맞는 가게가 없어요" desc="필터를 줄이거나 다른 지역을 골라 보세요." />
      <div v-else-if="data" class="grid" :style="{ opacity: loading ? .6 : 1 }">
        <RestaurantCard v-for="r in data.content" :key="r.restaurantId" :r="r" @fav="fav" />
      </div>

      <div v-if="data && data.totalPages > 1" class="pager">
        <button :disabled="q.page === 0" @click="q.page--"><Icon name="chevLeft" :size="18" /></button>
        <button v-for="p in data.totalPages" :key="p" :class="{ on: q.page === p - 1 }" @click="q.page = p - 1">{{ p }}</button>
        <button :disabled="q.page >= data.totalPages - 1" @click="q.page++"><Icon name="chev" :size="18" /></button>
      </div>
    </div>
  </div>
</template>

<style scoped>
.title-row { display: flex; align-items: flex-end; justify-content: space-between; }
h1 { font-size: 28px; font-weight: 900; letter-spacing: -0.03em; }
h1 span { color: var(--brand); }
.title-row p { margin-top: 6px; font-size: 14px; }
.filters { display: flex; align-items: center; gap: 8px; margin-top: 22px; flex-wrap: wrap; }
.select { height: 38px; padding: 0 32px 0 14px; border-radius: 999px; border: 0; box-shadow: inset 0 0 0 1px var(--gray-200); background: #fff url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' width='12' height='12' viewBox='0 0 24 24' fill='none' stroke='%236b7684' stroke-width='2.5'%3E%3Cpath d='M6 9l6 6 6-6'/%3E%3C/svg%3E") no-repeat right 12px center; appearance: none; font-size: 14px; font-weight: 600; cursor: pointer; outline: 0; }
.select.dark { background-color: var(--ink); color: #fff; box-shadow: none; background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' width='12' height='12' viewBox='0 0 24 24' fill='none' stroke='%23fff' stroke-width='2.5'%3E%3Cpath d='M6 9l6 6 6-6'/%3E%3C/svg%3E"); }
.select.plain { box-shadow: none; background-color: transparent; font-weight: 700; }
.search { margin-left: auto; display: flex; align-items: center; gap: 8px; width: 300px; height: 42px; padding: 0 14px; border-radius: 12px; background: #fff; box-shadow: inset 0 0 0 1px var(--gray-200); color: var(--gray-500); }
.search input { flex: 1; border: 0; outline: 0; background: none; font-size: 14px; color: var(--ink); }
.grid { display: grid; grid-template-columns: repeat(4, 1fr); gap: 18px; margin-top: 22px; }
@media (max-width: 1100px) { .grid { grid-template-columns: repeat(3, 1fr); } }
@media (max-width: 800px) { .grid { grid-template-columns: repeat(2, 1fr); } }
.pager { display: flex; justify-content: center; gap: 6px; margin-top: 32px; }
.pager button { min-width: 38px; height: 38px; border-radius: 10px; display: flex; align-items: center; justify-content: center; font-size: 14px; font-weight: 700; color: var(--gray-600); background: #fff; }
.pager button.on { background: var(--ink); color: #fff; }
.pager button:disabled { opacity: .35; }
</style>
