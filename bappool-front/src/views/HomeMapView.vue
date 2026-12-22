<script setup>
// 01 홈(지도) · 02 마커 선택 · 03 지역 선택 · 결과 없음 · 위치 권한 거부
import { ref, computed, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import KakaoMap from '@/components/KakaoMap.vue'
import RestaurantRow from '@/components/RestaurantRow.vue'
import RegionPicker from '@/components/RegionPicker.vue'
import PreviewCard from '@/components/PreviewCard.vue'
import ScoreBadge from '@/components/ScoreBadge.vue'
import EmptyState from '@/components/EmptyState.vue'
import Icon from '@/components/Icon.vue'
import { metaApi, restaurantApi } from '@/api'
import { useToast } from '@/stores/toast'

const router = useRouter()
const toast = useToast()
const mapRef = ref(null)

const districts = ref([])
const categories = ref([])
const districtId = ref(1)                 // 기본 강남구
const categoryId = ref(null)
const keyword = ref('')
const sort = ref('score')
const showRegion = ref(false)

const items = ref([])                     // 현재 지도 범위 안 가게 (S04 응답)
const loading = ref(false)
const bounds = ref(null)
const dirty = ref(false)                  // 지도를 움직였는데 아직 다시 찾지 않음
const selectedId = ref(null)
const summary = ref('')

const district = computed(() => districts.value.find((d) => d.districtId === districtId.value))
const filtered = computed(() => {
  let list = items.value
  if (keyword.value.trim()) list = list.filter((r) => (r.name + r.categoryName).includes(keyword.value.trim()))
  const s = { score: (a, b) => (b.weightedScore ?? 0) - (a.weightedScore ?? 0), reviews: (a, b) => b.reviewCount - a.reviewCount }
  return [...list].sort(s[sort.value])
})
const selected = computed(() => items.value.find((r) => r.restaurantId === selectedId.value))

async function search() {
  if (!bounds.value) return
  loading.value = true; dirty.value = false
  try {
    const { swLat, swLng, neLat, neLng } = bounds.value
    items.value = await restaurantApi.inBounds({ swLat, swLng, neLat, neLng, categoryId: categoryId.value || undefined })
  } catch (e) {
    toast.show(e.message || '가게를 불러오지 못했어요', 'error')
  } finally { loading.value = false }
}
let first = true
function onBounds(b) {
  bounds.value = b
  if (first) { first = false; search() } else dirty.value = true
}
function pickDistrict(id) {
  districtId.value = id; showRegion.value = false
  const d = district.value
  if (d) { mapRef.value?.panTo(d.centerLat, d.centerLng, 5); setTimeout(search, 450) }
}
function locate() {
  showRegion.value = false
  if (!navigator.geolocation) return toast.show('이 브라우저는 위치를 지원하지 않아요', 'error')
  navigator.geolocation.getCurrentPosition(
    (p) => { mapRef.value?.panTo(p.coords.latitude, p.coords.longitude, 4); setTimeout(search, 450) },
    () => toast.show('위치 권한이 꺼져 있어서 강남역 기준으로 보여드려요', 'error'),
    { timeout: 6000 },
  )
}
async function select(id) {
  selectedId.value = id; summary.value = ''
  const r = items.value.find((x) => x.restaurantId === id)
  if (r) mapRef.value?.panTo(r.lat, r.lng)
  try { summary.value = (await restaurantApi.summary(id)).oneLine } catch { /* 요약 없는 가게 */ }
}
function resetFilter() { categoryId.value = null; keyword.value = ''; search() }

watch(categoryId, search)
onMounted(async () => {
  ;[districts.value, categories.value] = await Promise.all([metaApi.districts(), metaApi.categories()])
})
</script>

<template>
  <div class="home">
    <KakaoMap ref="mapRef" class="map" :restaurants="filtered" :selected-id="selectedId" @bounds="onBounds" @select="select" />

    <!-- 왼쪽 목록 시트 -->
    <aside class="sheet">
      <div class="sheet-top">
        <div class="search-row">
          <button class="region" :class="{ on: showRegion }" @click="showRegion = !showRegion">
            <Icon name="pin" :size="17" />{{ district?.name || '지역' }}<Icon name="down" :size="15" />
          </button>
          <label class="search">
            <Icon name="search" :size="18" />
            <input v-model="keyword" placeholder="가게, 음식으로 검색" />
            <button v-if="keyword" class="clear" @click="keyword = ''"><Icon name="x" :size="16" /></button>
          </label>
        </div>
        <div class="chips">
          <button class="chip" :class="{ on: !categoryId }" @click="categoryId = null">전체</button>
          <button v-for="c in categories" :key="c.categoryId" class="chip" :class="{ on: categoryId === c.categoryId }" @click="categoryId = c.categoryId">{{ c.name }}</button>
        </div>
        <div class="list-head">
          <div><h2>이 지역 맛집 {{ filtered.length }}곳</h2><p>{{ district?.name }} · 밥풀 점수 높은 순</p></div>
          <select v-model="sort" class="sort"><option value="score">점수순</option><option value="reviews">후기 많은 순</option></select>
        </div>
      </div>

      <div class="list">
        <template v-if="loading && !items.length"><div v-for="i in 5" :key="i" class="skeleton" style="height:84px;margin:8px 12px" /></template>
        <EmptyState v-else-if="!filtered.length" title="이 지역엔 조건에 맞는 가게가 없어요" desc="지도를 옮기거나 넓혀서 다시 찾아보세요. 필터를 줄이면 더 많은 가게가 보여요.">
          <button class="btn btn-gray btn-sm" @click="resetFilter">필터 초기화</button>
          <button class="btn btn-line btn-sm" @click="router.push('/chat')">AI에게 물어보기</button>
        </EmptyState>
        <RestaurantRow v-for="r in filtered" v-else :key="r.restaurantId" :r="r" :active="r.restaurantId === selectedId" @click="select(r.restaurantId)" />
      </div>
      <div class="sheet-foot">
        <RouterLink :to="{ name: 'list', query: { districtId } }" class="btn btn-gray btn-block">음식점 목록에서 전체 보기</RouterLink>
      </div>

      <RegionPicker v-if="showRegion" class="region-pop" :districts="districts" :model-value="districtId"
                    @update:model-value="pickDistrict" @close="showRegion = false" @locate="locate" />
    </aside>

    <!-- 지도 위 컨트롤 -->
    <Transition name="pop">
      <button v-if="dirty" class="research" @click="search"><Icon name="refresh" :size="16" />이 지역에서 다시 찾기</button>
    </Transition>
    <div class="legend">
      <span>밥풀 점수</span><ScoreBadge grade="HONOR" small /><ScoreBadge grade="RECOMMENDED" small /><ScoreBadge grade="NORMAL" small /><ScoreBadge grade="BELOW" small /><ScoreBadge grade="COLLECTING" small />
    </div>
    <div class="ctrl">
      <button class="cbtn" title="내 위치" @click="locate"><Icon name="locate" :size="21" /></button>
      <div class="zoom"><button @click="mapRef?.zoomBy(-1)"><Icon name="plus" :size="20" /></button><button @click="mapRef?.zoomBy(1)"><Icon name="minus" :size="20" /></button></div>
    </div>
    <RouterLink to="/chat" class="ai-fab"><Icon name="spark" :size="18" />AI에게 맛집 묻기</RouterLink>

    <Transition name="pop">
      <PreviewCard v-if="selected" class="preview" :r="selected" :one-line="summary" @close="selectedId = null" />
    </Transition>
  </div>
</template>

<style scoped>
.home { position: relative; height: calc(100vh - var(--nav-h)); overflow: hidden; }
.map { position: absolute; inset: 0; }
.sheet { position: absolute; left: 20px; top: 20px; bottom: 20px; width: 384px; z-index: 5; background: #fff; border-radius: 24px; box-shadow: var(--sh-2); display: flex; flex-direction: column; }
.sheet-top { padding: 20px 20px 8px; }
.search-row { display: flex; gap: 8px; }
.region { display: flex; align-items: center; gap: 5px; height: 48px; padding: 0 12px; border-radius: 14px; background: var(--gray-100); font-size: 15px; font-weight: 800; white-space: nowrap; color: var(--ink); }
.region :deep(svg:first-child) { color: var(--brand); }
.region.on { background: var(--brand-50); color: var(--brand); box-shadow: inset 0 0 0 1.5px var(--brand); }
.search-row { min-width: 0; }
.search { flex: 1; min-width: 0; display: flex; align-items: center; gap: 8px; height: 48px; padding: 0 14px; border-radius: 14px; background: var(--gray-100); color: var(--gray-500); }
.search input { flex: 1; min-width: 0; border: 0; outline: 0; background: none; font-size: 15px; color: var(--ink); }
.clear { color: var(--gray-400); }
.chips { display: flex; gap: 6px; margin-top: 14px; overflow-x: auto; scrollbar-width: none; padding-bottom: 2px; }
.chips .chip { height: 32px; font-size: 13px; }
.list-head { display: flex; align-items: flex-end; margin-top: 18px; }
.list-head h2 { font-size: 20px; font-weight: 800; letter-spacing: -0.02em; }
.list-head p { font-size: 13px; color: var(--gray-600); margin-top: 2px; }
.sort { margin-left: auto; border: 0; background: none; font-size: 14px; font-weight: 700; color: var(--gray-700); cursor: pointer; outline: 0; }
.list { flex: 1; overflow-y: auto; padding: 4px 8px; }
.sheet-foot { padding: 12px 20px 18px; border-top: 1px solid var(--gray-100); }
.region-pop { position: absolute; left: 20px; top: 76px; z-index: 20; }

.research { position: absolute; left: calc(50% + 200px); top: 20px; transform: translateX(-50%); z-index: 6; display: flex; align-items: center; gap: 6px; height: 42px; padding: 0 18px; border-radius: 999px; background: #fff; box-shadow: var(--sh-2); font-size: 14px; font-weight: 700; }
.research :deep(svg) { color: var(--brand); }
.legend { position: absolute; right: 20px; top: 20px; z-index: 6; display: flex; align-items: center; gap: 6px; background: #fff; border-radius: 12px; padding: 8px 12px; box-shadow: var(--sh-1); }
.legend > span { font-size: 12px; font-weight: 700; color: var(--gray-600); margin-right: 2px; }
.ctrl { position: absolute; right: 20px; bottom: 96px; z-index: 6; display: flex; flex-direction: column; gap: 10px; }
.cbtn, .zoom button { width: 44px; height: 44px; display: flex; align-items: center; justify-content: center; color: var(--ink); }
.cbtn { border-radius: 12px; background: #fff; box-shadow: var(--sh-1); }
.zoom { border-radius: 12px; background: #fff; box-shadow: var(--sh-1); overflow: hidden; }
.zoom button + button { border-top: 1px solid var(--gray-100); }
.ai-fab { position: absolute; right: 20px; bottom: 24px; z-index: 6; display: flex; align-items: center; gap: 8px; height: 54px; padding: 0 22px; border-radius: 999px; background: var(--ink); color: #fff; font-size: 15px; font-weight: 800; box-shadow: var(--sh-2); }
.ai-fab :deep(svg) { color: var(--brand); }
.preview { position: absolute; left: 424px; bottom: 24px; z-index: 7; }
.pop-enter-active, .pop-leave-active { transition: all .2s; }
.pop-enter-from, .pop-leave-to { opacity: 0; transform: translateY(8px); }
.research.pop-enter-from, .research.pop-leave-to { transform: translate(-50%, -6px); }
</style>
