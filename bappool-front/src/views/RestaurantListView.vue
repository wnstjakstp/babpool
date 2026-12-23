<script setup>
// 04 음식점 목록 — S01 (구·카테고리·가격·명예만·검색·정렬·페이지)
import { ref, reactive, computed, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import RestaurantCard from '@/components/RestaurantCard.vue'
import EmptyState from '@/components/EmptyState.vue'
import SelectBox from '@/components/SelectBox.vue'
import { PRICE } from '@/utils/score'
import Icon from '@/components/Icon.vue'
import { metaApi, restaurantApi } from '@/api'
import { useAuthStore } from '@/stores/auth'
import { useToast } from '@/stores/toast'

const route = useRoute(); const router = useRouter()
const auth = useAuthStore(); const toast = useToast()
const districts = ref([]); const categories = ref([])
// districtId가 null이면 서울 전체
const q = reactive({ districtId: route.query.districtId === 'all' ? null : Number(route.query.districtId) || 1, categoryId: null, priceLevel: null, badge: null, q: '', sort: 'score', page: 0, size: 12 })
const data = ref(null); const loading = ref(false)
const keyword = ref('')
const SORT_DESC = { score: '리뷰어 신뢰도를 반영한 밥풀 점수 순이에요', reviews: '후기가 많은 순이에요', latest: '최근에 등록된 순이에요' }

let seq = 0 // 조건을 빨리 바꿔도 마지막 요청의 결과만 보여준다
async function load() {
  const my = ++seq
  loading.value = true
  try {
    const res = await restaurantApi.list({ ...q, districtId: q.districtId || undefined, q: q.q || undefined, categoryId: q.categoryId || undefined, priceLevel: q.priceLevel || undefined, badge: q.badge || undefined })
    if (my === seq) data.value = res
  } catch (e) { if (my === seq) toast.show(e.message, 'error') } finally { if (my === seq) loading.value = false }
}
watch(() => [q.districtId, q.categoryId, q.priceLevel, q.badge, q.sort], reload)
watch(() => q.page, load)
// 첫 페이지로 돌아가서 다시 찾는다. 페이지가 바뀌면 위 watch가 부르므로 직접 부르지 않는다
function reload() { if (q.page) q.page = 0; else load() }
function go(p) { q.page = p; window.scrollTo({ top: 0 }) }
// 페이지가 많으면 지금 페이지 근처 5개와 처음·끝만 보여준다 (0은 … 자리)
const pages = computed(() => {
  const n = data.value?.totalPages || 0, cur = q.page + 1
  if (n <= 7) return Array.from({ length: n }, (_, i) => i + 1)
  const from = Math.max(2, Math.min(cur - 2, n - 5)), to = Math.min(n - 1, Math.max(cur + 2, 6))
  const mid = Array.from({ length: to - from + 1 }, (_, i) => from + i)
  return [1, ...(from > 2 ? [0] : []), ...mid, ...(to < n - 1 ? [0] : []), n]
})
let t; watch(keyword, (v) => { clearTimeout(t); t = setTimeout(() => { q.q = v.trim(); reload() }, 300) })

async function fav(r) {
  if (!auth.me) return router.push({ name: 'login', query: { redirect: route.fullPath } })
  try {
    r.favorite ? await restaurantApi.unfavorite(r.restaurantId) : await restaurantApi.favorite(r.restaurantId)
    r.favorite = !r.favorite; toast.show(r.favorite ? '찜했어요' : '찜을 취소했어요')
  } catch (e) { toast.show(e.message, 'error') }
}
function resetFilter() { keyword.value = ''; clearTimeout(t); Object.assign(q, { q: '', categoryId: null, priceLevel: null, badge: null }); reload() }
const dName = () => !q.districtId ? '서울 전체' : districts.value.find((d) => d.districtId === q.districtId)?.name || ''
onMounted(async () => { [districts.value, categories.value] = await Promise.all([metaApi.districts(), metaApi.categories()]); load() })
</script>

<template>
  <div class="page-gray">
    <div class="page">
      <div class="title-row">
        <div><h1>{{ dName() }} 맛집 <span v-if="data">{{ data.totalElements }}곳</span></h1><p class="muted">{{ SORT_DESC[q.sort] }}</p></div>
        <RouterLink to="/" class="btn btn-line btn-sm"><Icon name="map" :size="17" />지도로 보기</RouterLink>
      </div>

      <div class="filters">
        <SelectBox v-model="q.districtId" label="지역"><option :value="null">서울 전체</option><option v-for="d in districts" :key="d.districtId" :value="d.districtId">{{ d.name }}</option></SelectBox>
        <SelectBox v-model="q.categoryId" label="카테고리"><option :value="null">카테고리 전체</option><option v-for="c in categories" :key="c.categoryId" :value="c.categoryId">{{ c.name }}</option></SelectBox>
        <SelectBox v-model="q.priceLevel" label="가격대"><option :value="null">가격대 전체</option><option v-for="(name, n) in PRICE" :key="n" :value="Number(n)">{{ name }}</option></SelectBox>
        <button type="button" class="chip only" :aria-pressed="q.badge === 'HONOR'" :class="{ on: q.badge === 'HONOR' }" @click="q.badge = q.badge === 'HONOR' ? null : 'HONOR'">POOL 명예만</button>
        <label class="search"><Icon name="search" :size="18" /><input v-model="keyword" placeholder="가게, 음식 검색" aria-label="가게, 음식 검색" /></label>
        <SelectBox v-model="q.sort" label="정렬" plain><option value="score">밥풀 점수순</option><option value="reviews">후기 많은 순</option><option value="latest">최신 등록순</option></SelectBox>
      </div>

      <div v-if="loading && !data" class="grid"><div v-for="i in 8" :key="i" class="skeleton" style="height:243px" /></div>
      <EmptyState v-else-if="data && !data.content.length" title="조건에 맞는 가게가 없어요" desc="필터를 줄이거나 다른 지역을 골라 보세요."><button type="button" class="btn btn-gray btn-sm" @click="resetFilter">필터 초기화</button></EmptyState>
      <div v-else-if="data" class="grid" :style="{ opacity: loading ? .6 : 1 }">
        <RestaurantCard v-for="r in data.content" :key="r.restaurantId" :r="r" @fav="fav" />
      </div>

      <nav v-if="data && data.totalPages > 1" class="pager" aria-label="페이지">
        <button :disabled="q.page === 0" aria-label="이전 페이지" @click="go(q.page - 1)"><Icon name="chevLeft" :size="18" /></button>
        <template v-for="(p, i) in pages" :key="i">
          <button v-if="p" :class="{ on: q.page === p - 1 }" :aria-label="`${p}페이지`" :aria-current="q.page === p - 1 ? 'page' : undefined" @click="go(p - 1)">{{ p }}</button>
          <span v-else class="gap">…</span>
        </template>
        <button :disabled="q.page >= data.totalPages - 1" aria-label="다음 페이지" @click="go(q.page + 1)"><Icon name="chev" :size="18" /></button>
      </nav>
    </div>
  </div>
</template>

<style scoped>
.title-row { display: flex; align-items: flex-end; justify-content: space-between; }
h1 span { color: var(--brand-strong); }
.title-row p { margin-top: var(--s-1); }
.filters { display: flex; align-items: center; gap: var(--s-2); margin-top: var(--s-5); flex-wrap: wrap; }
.only { height: 40px; padding: 0 var(--s-4); }
.search { margin-left: auto; width: 280px; height: 40px; }
.search input { font-size: var(--fs-sub); }
.grid { display: grid; grid-template-columns: repeat(4, minmax(0, 1fr)); gap: var(--s-4); margin-top: var(--s-5); transition: opacity var(--fast); }
@media (max-width: 1100px) { .grid { grid-template-columns: repeat(3, minmax(0, 1fr)); } }
@media (max-width: 800px) { .grid { grid-template-columns: repeat(2, minmax(0, 1fr)); } .search { margin-left: 0; width: 100%; } }
.pager { display: flex; justify-content: center; gap: var(--s-1); margin-top: var(--s-6); }
.pager button { min-width: 40px; height: 40px; border-radius: var(--r-md); display: flex; align-items: center; justify-content: center; font-size: var(--fs-sub); font-weight: 700; color: var(--gray-700); transition: background var(--fast); }
.pager button:hover:not(:disabled, .on) { background: var(--gray-200); }
.pager button.on { background: var(--ink); color: var(--white); }
.pager button:disabled { color: var(--gray-400); cursor: not-allowed; }
.pager .gap { min-width: 24px; text-align: center; line-height: 40px; color: var(--gray-600); }
</style>
