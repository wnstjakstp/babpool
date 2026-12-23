<script setup>
// 01 홈(지도) · 02 마커 선택 · 03 지역 선택 · 결과 없음 · 위치 권한 거부
import { ref, computed, nextTick, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import KakaoMap from '@/components/KakaoMap.vue'
import RestaurantRow from '@/components/RestaurantRow.vue'
import RegionPicker from '@/components/RegionPicker.vue'
import PreviewCard from '@/components/PreviewCard.vue'
import ScoreBadge from '@/components/ScoreBadge.vue'
import EmptyState from '@/components/EmptyState.vue'
import SelectBox from '@/components/SelectBox.vue'
import Icon from '@/components/Icon.vue'
import { metaApi, restaurantApi } from '@/api'
import { useToast } from '@/stores/toast'

const router = useRouter()
const toast = useToast()
const mapRef = ref(null)
// 왼쪽 목록 패널(약 420px)이 지도를 가려서, 구의 가운데가 패널 오른쪽 빈 곳에 오게 중심을 서쪽으로 옮긴다 (확대 5에서 약 210px)
const PANEL_SHIFT = window.innerWidth > 760 ? 0.0096 : 0
const GANGNAM = { lat: 37.5172, lng: 127.0473 - PANEL_SHIFT } // 첫 화면: 기본으로 고른 강남구
const HOME_LEVEL = 5                      // 카카오 확대 수준: 동네 단위로 역과 큰 길이 보이는 정도 (작을수록 확대)

const districts = ref([])
const categories = ref([])
const districtId = ref(1)                 // 기본 강남구
const categoryId = ref(null)
const keyword = ref('')
const sort = ref('score')
const showRegion = ref(false)

const items = ref([])                     // 목록과 핀에 보이는 지도 범위 안 가게 (S04 응답)
const loading = ref(false)
const bounds = ref(null)
const dirty = ref(false)                  // 지도를 움직였는데 아직 다시 찾지 않음
const selectedId = ref(null)
const summary = ref('')
const error = ref('')
const listEl = ref(null)

const district = computed(() => districts.value.find((d) => d.districtId === districtId.value))
const filtered = computed(() => {
  let list = items.value
  if (keyword.value.trim()) list = list.filter((r) => (r.name + r.categoryName).includes(keyword.value.trim()))
  const rank = (r) => (r.collecting ? -1 : r.weightedScore ?? -1) // 평가 수집 중인 가게는 점수순에서 맨 뒤
  const s = { score: (a, b) => rank(b) - rank(a), reviews: (a, b) => b.reviewCount - a.reviewCount }
  return [...list].sort(s[sort.value])
})
const selected = computed(() => items.value.find((r) => r.restaurantId === selectedId.value))

// 목록의 기준: 'gu' 고른 구 전체(S01) · 'area' 지금 지도 화면(S04) · 'near' 내 위치 주변(S04)
// 제목, 지역 버튼, 아래 버튼이 모두 이 값을 따라가서 화면 글자와 목록이 어긋나지 않는다
const scope = ref('gu')
const scopeName = computed(() => ({ gu: district.value?.name || '강남구', area: '지도 영역', near: '내 주변' }[scope.value]))
let seq = 0, waiting = false
async function search() {
  if (scope.value !== 'gu' && !bounds.value) return
  const my = ++seq // 빨리 여러 번 바꿔도 마지막 결과만 보여준다
  loading.value = true; dirty.value = false; error.value = ''; waiting = false
  const category = categoryId.value || undefined
  try {
    let list
    if (scope.value === 'gu') list = (await restaurantApi.list({ districtId: districtId.value, categoryId: category, size: 50 })).content
    else {
      const { swLat, swLng, neLat, neLng } = bounds.value
      list = await restaurantApi.inBounds({ swLat, swLng, neLat, neLng, categoryId: category })
    }
    if (my === seq) items.value = list
  } catch (e) {
    if (my === seq) { items.value = []; error.value = e.message || '잠시 후 다시 시도해 주세요' }
  } finally { if (my === seq) loading.value = false }
}
function onBounds(b) {
  bounds.value = b
  if (waiting) search()
  else if (b.byUser) dirty.value = true // 직접 지도를 옮겼을 때만 "다시 찾기"를 보여준다
}
function searchArea() { scope.value = 'area'; search() }
// 내 위치로 지도를 옮기고, 옮긴 범위가 도착하면(onBounds) 다시 찾는다
function moveAndSearch(lat, lng, level) {
  waiting = true; selectedId.value = null
  mapRef.value?.panTo(lat, lng, level)
  setTimeout(() => { if (waiting) search() }, 1200) // 이미 그 자리라 범위 이벤트가 안 올 때
}
function pickDistrict(id) {
  districtId.value = id; scope.value = 'gu'; showRegion.value = false; selectedId.value = null
  if (district.value) mapRef.value?.panTo(district.value.centerLat, district.value.centerLng - PANEL_SHIFT, HOME_LEVEL)
  search()
}
function locate() {
  showRegion.value = false
  if (!navigator.geolocation) return toast.show('이 브라우저는 위치를 지원하지 않아요', 'error')
  navigator.geolocation.getCurrentPosition(
    (p) => { scope.value = 'near'; moveAndSearch(p.coords.latitude, p.coords.longitude, 4) },
    () => toast.show('현재 위치를 알 수 없어요. 브라우저의 위치 권한을 확인해 주세요', 'error'),
    { timeout: 6000 },
  )
}
async function select(id) {
  selectedId.value = id; summary.value = ''
  const r = items.value.find((x) => x.restaurantId === id)
  if (r) mapRef.value?.panTo(r.lat, r.lng)
  nextTick(() => listEl.value?.querySelector('[aria-current]')?.scrollIntoView({ block: 'nearest' })) // 핀을 눌러도 목록에서 보이게
  try {
    const s = await restaurantApi.summary(id)
    if (selectedId.value === id) summary.value = s.oneLine // 그 사이 다른 가게를 골랐으면 무시
  } catch { /* 요약 없는 가게 */ }
}
function resetFilter() { keyword.value = ''; if (categoryId.value) categoryId.value = null; else search() } // 카테고리가 바뀌면 watch가 다시 찾는다

watch(categoryId, search)
onMounted(async () => {
  search()
  try { [districts.value, categories.value] = await Promise.all([metaApi.districts(), metaApi.categories()]) }
  catch (e) { toast.show(e.message || '지역 정보를 불러오지 못했어요', 'error') }
})
</script>

<template>
  <div class="home">
    <h1 class="sr">지도에서 맛집 찾기</h1>
    <KakaoMap ref="mapRef" class="map" :level="HOME_LEVEL" :center="GANGNAM" :restaurants="filtered" :selected-id="selectedId" @bounds="onBounds" @select="select" />

    <!-- 왼쪽 목록 패널 -->
    <aside class="sheet">
      <div class="sheet-top">
        <div class="search-row">
          <button type="button" class="region" :class="{ on: showRegion }" :aria-expanded="showRegion" @click="showRegion = !showRegion">
            {{ scopeName }}<Icon name="down" :size="16" />
          </button>
          <label class="search">
            <Icon name="search" :size="18" />
            <input v-model="keyword" placeholder="가게, 음식 검색" aria-label="가게, 음식 검색" />
            <button v-if="keyword" type="button" class="icon-btn clear" aria-label="검색어 지우기" @click="keyword = ''"><Icon name="x" :size="16" /></button>
          </label>
        </div>
        <div class="chips" role="group" aria-label="카테고리">
          <button type="button" class="chip" :class="{ on: !categoryId }" :aria-pressed="!categoryId" @click="categoryId = null">전체</button>
          <button v-for="c in categories" :key="c.categoryId" type="button" class="chip" :class="{ on: categoryId === c.categoryId }" :aria-pressed="categoryId === c.categoryId" @click="categoryId = c.categoryId">{{ c.name }}</button>
        </div>
      </div>
      <div class="list-head">
        <h2>{{ scopeName }} 맛집 <span class="num">{{ filtered.length }}</span>곳</h2>
        <SelectBox v-model="sort" label="정렬" plain><option value="score">점수 높은 순</option><option value="reviews">후기 많은 순</option></SelectBox>
      </div>

      <div ref="listEl" class="list" :aria-busy="loading">
        <template v-if="loading && !items.length">
          <div v-for="i in 6" :key="i" class="sk"><div class="skeleton sq" /><div class="ln"><div class="skeleton" style="width:60%" /><div class="skeleton" style="width:85%" /><div class="skeleton" style="width:45%" /></div></div>
        </template>
        <EmptyState v-else-if="error" icon="alert" title="가게를 불러오지 못했어요" :desc="error"><button type="button" class="btn btn-gray btn-sm" @click="search">다시 시도</button></EmptyState>
        <EmptyState v-else-if="!filtered.length" title="조건에 맞는 가게가 없어요" desc="지도를 옮기거나 필터를 줄여 보세요.">
          <button type="button" class="btn btn-gray btn-sm" @click="resetFilter">필터 초기화</button>
          <button type="button" class="btn btn-line btn-sm" @click="router.push('/chat')">AI에게 물어보기</button>
        </EmptyState>
        <RestaurantRow v-for="r in filtered" v-else :key="r.restaurantId" :r="r" :active="r.restaurantId === selectedId" @click="select(r.restaurantId)" />
      </div>
      <div class="sheet-foot">
        <RouterLink :to="{ name: 'list', query: { districtId: scope === 'gu' ? districtId : 'all' } }" class="btn btn-gray btn-block">{{ scope === 'gu' ? district?.name || '강남구' : '서울' }} 전체 목록 보기</RouterLink>
      </div>

      <Transition name="pop">
        <RegionPicker v-if="showRegion" class="region-pop" :districts="districts" :model-value="scope === 'gu' ? districtId : null"
                      @update:model-value="pickDistrict" @close="showRegion = false" @locate="locate" />
      </Transition>
    </aside>

    <!-- 지도 위 컨트롤 -->
    <Transition name="pop">
      <button v-if="dirty" type="button" class="research" @click="searchArea"><Icon name="refresh" :size="16" />이 지역에서 다시 찾기</button>
    </Transition>
    <div class="legend" aria-label="점수 배지 안내">
      <ScoreBadge grade="HONOR" /><span>4.0 이상</span><ScoreBadge grade="RECOMMENDED" /><span>3.5 이상</span><ScoreBadge grade="NORMAL" /><span>3.0 이상</span>
    </div>
    <div class="ctrl">
      <button type="button" class="cbtn" aria-label="내 위치로 이동" @click="locate"><Icon name="locate" :size="20" /></button>
      <div class="zoom"><button type="button" aria-label="지도 확대" @click="mapRef?.zoomBy(-1)"><Icon name="plus" :size="20" /></button><button type="button" aria-label="지도 축소" @click="mapRef?.zoomBy(1)"><Icon name="minus" :size="20" /></button></div>
    </div>
    <RouterLink to="/chat" class="ai-fab"><Icon name="spark" :size="18" />AI에게 맛집 묻기</RouterLink>

    <Transition name="pop">
      <PreviewCard v-if="selected" class="preview" :r="selected" :one-line="summary" @close="selectedId = null" />
    </Transition>
  </div>
</template>

<style scoped>
.home { position: relative; height: calc(100vh - var(--nav-h)); min-height: 560px; overflow: hidden; }
.sr { position: absolute; width: 1px; height: 1px; overflow: hidden; clip-path: inset(50%); }
.map { position: absolute; inset: 0; }
.sheet { position: absolute; left: var(--s-4); top: var(--s-4); bottom: var(--s-4); width: 392px; z-index: 8; background: var(--white); border-radius: var(--r-lg); box-shadow: var(--sh-2); display: flex; flex-direction: column; }
.sheet-top { padding: var(--s-4) var(--s-4) 0; }
.search-row { display: flex; gap: var(--s-2); }
.region { display: flex; align-items: center; flex: none; gap: var(--s-1); height: 48px; padding: 0 var(--s-3) 0 var(--s-4); border-radius: var(--r-md); background: var(--gray-100); font-weight: 700; white-space: nowrap; transition: background var(--fast); }
.region:hover, .region.on { background: var(--gray-200); }
.region svg { transition: transform var(--slow) var(--ease); }
.region.on svg { transform: rotate(180deg); }
.search { flex: 1; min-width: 0; }
.clear { width: 28px; height: 28px; }
/* 칩은 가로로 스크롤되고, 오른쪽 끝을 흐리게 해서 더 있다는 것을 보여준다 */
.chips { display: flex; gap: 6px; margin: var(--s-3) calc(var(--s-4) * -1) 0; padding: 2px var(--s-5) 2px var(--s-4); overflow-x: auto; scrollbar-width: none; mask-image: linear-gradient(90deg, #000 calc(100% - 40px), transparent); }
.chips::-webkit-scrollbar { display: none; }
.list-head { display: flex; align-items: center; justify-content: space-between; padding: var(--s-4) var(--s-3) var(--s-2) var(--s-4); }
.list { flex: 1; min-height: 0; overflow-y: auto; padding: 0 var(--s-1) var(--s-2); scrollbar-width: thin; scrollbar-color: var(--gray-300) transparent; }
.sk { display: flex; gap: var(--s-4); padding: var(--s-3); }
.sq { width: 72px; height: 72px; flex: none; }
.ln { flex: 1; display: flex; flex-direction: column; justify-content: center; gap: var(--s-2); }
.ln .skeleton { height: 14px; border-radius: var(--r-xs); }
.sheet-foot { padding: var(--s-3) var(--s-4) var(--s-4); border-top: 1px solid var(--gray-200); }
.region-pop { position: absolute; left: var(--s-4); top: 72px; z-index: 20; }

.research { position: absolute; left: 424px; top: var(--s-4); z-index: 6; display: flex; align-items: center; gap: 6px; height: 40px; padding: 0 var(--s-4); border-radius: var(--r-full); background: var(--brand-strong); color: var(--white); box-shadow: var(--sh-2); font-size: var(--fs-sub); font-weight: 700; transition: background var(--fast); }
.research:hover { background: var(--brand-hover); }
.legend { position: absolute; right: var(--s-4); top: var(--s-4); z-index: 6; display: flex; align-items: center; gap: 6px; height: 40px; background: var(--white); border-radius: var(--r-md); padding: 0 var(--s-3); box-shadow: var(--sh-2); font-size: var(--fs-badge); color: var(--gray-700); }
.legend span + .badge { margin-left: var(--s-2); }
.ctrl { position: absolute; right: var(--s-4); bottom: 96px; z-index: 6; display: flex; flex-direction: column; gap: var(--s-2); }
.cbtn, .zoom { border-radius: var(--r-md); background: var(--white); box-shadow: var(--sh-2); overflow: hidden; }
.cbtn, .zoom button { width: 44px; height: 44px; display: flex; align-items: center; justify-content: center; color: var(--gray-800); transition: background var(--fast); }
.cbtn:hover, .zoom button:hover { background: var(--gray-100); }
.zoom button:focus-visible { outline-offset: -2px; }
.zoom button + button { border-top: 1px solid var(--gray-200); }
.ai-fab { position: absolute; right: var(--s-4); bottom: var(--s-6); z-index: 6; display: flex; align-items: center; gap: var(--s-2); height: 48px; padding: 0 var(--s-5) 0 var(--s-4); border-radius: var(--r-full); background: var(--ink); color: var(--white); font-weight: 700; box-shadow: var(--sh-2); transition: background var(--fast); }
.ai-fab:hover { background: var(--gray-800); }
.ai-fab svg { color: var(--gold); }
.preview { position: absolute; left: 424px; bottom: var(--s-4); z-index: 7; }
.pop-enter-active, .pop-leave-active { transition: opacity var(--fast), transform var(--slow) var(--ease); }
.pop-enter-from, .pop-leave-to { opacity: 0; transform: translateY(8px); }
@media (max-width: 760px) {
  .sheet { left: 0; right: 0; bottom: 0; top: 45%; width: auto; border-radius: var(--r-lg) var(--r-lg) 0 0; }
  .legend, .ai-fab, .ctrl { display: none; }
  .research { left: 50%; transform: translateX(-50%); }
  .region-pop { left: var(--s-2); right: var(--s-2); width: auto; top: auto; bottom: var(--s-2); }
  .preview { left: var(--s-2); right: var(--s-2); width: auto; bottom: auto; top: var(--s-2); }
}
</style>
