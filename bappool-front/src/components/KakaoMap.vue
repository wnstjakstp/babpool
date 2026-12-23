<script setup>
// 홈·챗봇·상세에서 쓰는 지도.
// - VITE_KAKAO_MAP_KEY 가 있으면 실제 카카오맵 + CustomOverlay 점수 핀
// - 키가 없으면 같은 동작(드래그·줌·범위 이벤트)을 하는 샘플 지도
// bounds 이벤트의 byUser: 사용자가 직접 끌거나 확대했으면 true, 화면 코드가 옮겼으면(panTo·fitTo) false
import { ref, watch, onMounted, onBeforeUnmount, computed, nextTick } from 'vue'
import { loadKakao, KAKAO_KEY } from '@/composables/kakaoLoader'
import { markerHtml } from '@/utils/marker'

const props = defineProps({
  restaurants: { type: Array, default: () => [] },
  selectedId: { type: Number, default: null },
  center: { type: Object, default: () => ({ lat: 37.4979, lng: 127.0276 }) }, // 강남역
  level: { type: Number, default: 5 },
  labels: { type: Object, default: null }, // { [restaurantId]: { no: 1, name: '을지 돈카츠' } }
  interactive: { type: Boolean, default: true },
})
const emit = defineEmits(['bounds', 'select', 'ready'])
const el = ref(null)
const mode = ref(KAKAO_KEY ? 'loading' : 'mock')

/* ---------------- 카카오 모드 ---------------- */
let map = null, kakao = null, overlays = [], idleTimer = null
let byCode = false, codeTimer = null
function markByCode() { byCode = true; clearTimeout(codeTimer); codeTimer = setTimeout(() => { byCode = false }, 1500) } // 이미 그 자리면 idle이 안 와서 시간으로도 푼다
function emitBounds() {
  const b = map.getBounds(), sw = b.getSouthWest(), ne = b.getNorthEast()
  emit('bounds', { swLat: sw.getLat(), swLng: sw.getLng(), neLat: ne.getLat(), neLng: ne.getLng(), level: map.getLevel(), byUser: !byCode })
  byCode = false
}
// 겹칠 때 위로 올라오는 순서: 선택 > 명예 > 추천 > 나머지
const zOf = (r) => (r.restaurantId === props.selectedId ? 10 : r.collecting ? 1 : { HONOR: 4, RECOMMENDED: 3, NORMAL: 2 }[r.badge] || 1)
function drawKakao() {
  overlays.forEach((o) => o.setMap(null))
  overlays = props.restaurants.map((r) => {
    const div = document.createElement('div')
    div.innerHTML = markerHtml(r, { selected: r.restaurantId === props.selectedId, label: props.labels?.[r.restaurantId] })
    div.firstChild.addEventListener('click', () => emit('select', r.restaurantId))
    const o = new kakao.maps.CustomOverlay({ position: new kakao.maps.LatLng(r.lat, r.lng), content: div.firstChild, yAnchor: 1, zIndex: zOf(r) })
    o.setMap(map)
    return o
  })
}
async function initKakao() {
  try {
    kakao = await loadKakao()
    map = new kakao.maps.Map(el.value, { center: new kakao.maps.LatLng(props.center.lat, props.center.lng), level: props.level, draggable: props.interactive, scrollwheel: props.interactive })
    map.setCopyrightPosition(kakao.maps.CopyrightPosition.BOTTOMRIGHT, true) // 왼쪽 목록 패널에 로고가 가리지 않게
    kakao.maps.event.addListener(map, 'idle', () => { clearTimeout(idleTimer); idleTimer = setTimeout(emitBounds, 300) })
    kakao.maps.event.addListener(map, 'dragstart', () => { byCode = false })
    mode.value = 'kakao'; byCode = true
    drawKakao(); emitBounds(); emit('ready')
  } catch {
    mode.value = 'mock' // 키가 틀렸거나 도메인 미등록이면 목업으로
    await nextTick(); initMock()
  }
}

/* ---------------- 목업 모드 ---------------- */
const size = ref({ w: 800, h: 600 })
const bounds = ref(null)
const SPAN = (lv) => ({ lat: 0.024 * 2 ** (lv - 5), lng: 0.032 * 2 ** (lv - 5) })
let mockLevel = props.level, ro = null, drag = null
// 배경 무늬도 지도와 같이 움직이게 한다
const mapOffset = computed(() => {
  const b = bounds.value; if (!b) return null
  const x = (-(b.swLng - 127) / (b.neLng - b.swLng)) * size.value.w, y = ((b.neLat - 37.51) / (b.neLat - b.swLat)) * size.value.h
  return { backgroundPosition: `${x}px ${y}px` }
})
function setCenter(lat, lng, lv = mockLevel) {
  mockLevel = lv
  const s = SPAN(lv), ratio = size.value.w / size.value.h
  const lngSpan = s.lat * ratio * 1.26
  bounds.value = { swLat: lat - s.lat / 2, neLat: lat + s.lat / 2, swLng: lng - lngSpan / 2, neLng: lng + lngSpan / 2, level: lv }
}
// 샘플 지도의 공원 [위도, 경도, 너비, 높이]
const PARKS = [[37.5045, 127.0335, 0.009, 0.0045], [37.4925, 127.0205, 0.006, 0.005], [37.562, 126.893, 0.010, 0.006], [37.571, 126.991, 0.008, 0.005], [37.5665, 127.042, 0.009, 0.005]]
const parks = computed(() => {
  const b = bounds.value; if (!b) return []
  const px = size.value.w / (b.neLng - b.swLng), py = size.value.h / (b.neLat - b.swLat)
  return PARKS.map(([lat, lng, w, h]) => ({ left: `${(lng - b.swLng) * px}px`, top: `${(b.neLat - lat) * py}px`, width: `${w * px}px`, height: `${h * py}px` }))
})
const toXY = (r) => {
  const b = bounds.value; if (!b) return { x: -99, y: -99 }
  return { x: ((r.lng - b.swLng) / (b.neLng - b.swLng)) * size.value.w, y: ((b.neLat - r.lat) / (b.neLat - b.swLat)) * size.value.h }
}
const mockPins = computed(() => props.restaurants.map((r) => ({ r, ...toXY(r) })).filter((p) => p.x > -60 && p.y > -10 && p.x < size.value.w + 60 && p.y < size.value.h + 60))
function initMock() {
  const rect = el.value.getBoundingClientRect()
  size.value = { w: rect.width || 800, h: rect.height || 600 }
  setCenter(props.center.lat, props.center.lng, props.level)
  emit('bounds', { ...bounds.value }); emit('ready')
  ro = new ResizeObserver(([e]) => {
    size.value = { w: e.contentRect.width || 800, h: e.contentRect.height || 600 }
    const b = bounds.value; setCenter((b.swLat + b.neLat) / 2, (b.swLng + b.neLng) / 2)
  })
  ro.observe(el.value)
}
function down(e) { if (!props.interactive || e.target.closest('.pin')) return; drag = { x: e.clientX, y: e.clientY, b: { ...bounds.value } }; el.value.setPointerCapture(e.pointerId) }
function move(e) {
  if (!drag) return
  const dx = e.clientX - drag.x, dy = e.clientY - drag.y, b = drag.b
  const lngPer = (b.neLng - b.swLng) / size.value.w, latPer = (b.neLat - b.swLat) / size.value.h
  bounds.value = { ...b, swLng: b.swLng - dx * lngPer, neLng: b.neLng - dx * lngPer, swLat: b.swLat + dy * latPer, neLat: b.neLat + dy * latPer }
  drag.moved = Math.abs(dx) + Math.abs(dy) > 4
}
function up() { if (drag) { const moved = drag.moved; drag = null; if (moved) emit('bounds', { ...bounds.value, byUser: true }) } }
function zoom(d) {
  const b = bounds.value; const lat = (b.swLat + b.neLat) / 2, lng = (b.swLng + b.neLng) / 2
  setCenter(lat, lng, Math.min(9, Math.max(2, mockLevel + d))); emit('bounds', { ...bounds.value, byUser: true })
}

/* ---------------- 공통 ---------------- */
function panTo(lat, lng, lv) {
  if (mode.value === 'kakao') { markByCode(); if (lv) map.setLevel(lv); map.panTo(new kakao.maps.LatLng(lat, lng)) }
  else if (bounds.value) { setCenter(lat, lng, lv || mockLevel); emit('bounds', { ...bounds.value }) }
}
// 여러 가게가 한 화면에 다 보이게 맞춘다 (챗봇 추천)
function fitTo(points) {
  if (!points?.length) return
  if (points.length === 1) return panTo(points[0].lat, points[0].lng, 4)
  if (mode.value === 'kakao') {
    markByCode()
    const b = new kakao.maps.LatLngBounds()
    points.forEach((p) => b.extend(new kakao.maps.LatLng(p.lat, p.lng)))
    return map.setBounds(b, 100, 100, 100, 100)
  }
  if (!bounds.value) return
  const lats = points.map((p) => p.lat), lngs = points.map((p) => p.lng)
  const dLat = Math.max(...lats) - Math.min(...lats), dLng = Math.max(...lngs) - Math.min(...lngs)
  let lv = 3
  while (lv < 9 && (dLat > SPAN(lv).lat * 0.6 || dLng > SPAN(lv).lat * (size.value.w / size.value.h) * 1.26 * 0.6)) lv++
  panTo((Math.max(...lats) + Math.min(...lats)) / 2, (Math.max(...lngs) + Math.min(...lngs)) / 2, lv)
}
function zoomBy(d) { if (mode.value === 'kakao') map.setLevel(map.getLevel() + d, { animate: true }); else zoom(d) }
defineExpose({ panTo, zoomBy, fitTo })

watch(() => [props.restaurants, props.selectedId, props.labels], () => { if (mode.value === 'kakao') drawKakao() }, { deep: false })
onMounted(() => (KAKAO_KEY ? initKakao() : initMock()))
onBeforeUnmount(() => { clearTimeout(idleTimer); clearTimeout(codeTimer); ro?.disconnect(); overlays.forEach((o) => o.setMap(null)) })
</script>

<template>
  <div class="map-wrap">
    <div ref="el" class="map" :class="mode" @pointerdown="down" @pointermove="move" @pointerup="up" @pointercancel="up">
      <template v-if="mode === 'mock'">
        <span v-for="(p, i) in parks" :key="'park' + i" class="park" :style="p" />
        <span class="roads" :style="mapOffset" />
        <div v-for="p in mockPins" :key="p.r.restaurantId" class="mock-pin" :style="{ left: p.x + 'px', top: p.y + 'px', zIndex: zOf(p.r) }"
             @click.stop="emit('select', p.r.restaurantId)"
             v-html="markerHtml(p.r, { selected: p.r.restaurantId === selectedId, label: labels?.[p.r.restaurantId] })" />
      </template>
    </div>
    <div v-if="mode === 'mock' && interactive" class="mock-note">샘플 지도예요. 실제 거리와 다를 수 있어요</div>
    <slot :zoom-by="zoomBy" />
  </div>
</template>

<style scoped>
.map-wrap { position: relative; width: 100%; height: 100%; overflow: hidden; }
.map { width: 100%; height: 100%; }
.map.mock {
  position: relative; cursor: grab; touch-action: none; user-select: none;
  background-color: var(--map-land);
}
/* 타일 이미지에만 필터. 점수 핀(CustomOverlay)과 카카오 로고는 그대로 둔다 */
.map.kakao :deep(img[src*='/tile/']) { filter: var(--map-filter); }
.park { position: absolute; border-radius: var(--r-xl); background: var(--map-park); }
.roads {
  position: absolute; inset: 0; pointer-events: none; background-size: 240px 190px;
  background-image:
    linear-gradient(90deg, transparent 218px, var(--map-road) 218px 226px, transparent 226px),
    linear-gradient(0deg, transparent 168px, var(--map-road) 168px 176px, transparent 176px),
    linear-gradient(90deg, transparent 58px, var(--map-lane) 58px 61px, transparent 61px 138px, var(--map-lane) 138px 141px, transparent 141px),
    linear-gradient(0deg, transparent 46px, var(--map-lane) 46px 49px, transparent 49px 108px, var(--map-lane) 108px 111px, transparent 111px);
}
.map.mock:active { cursor: grabbing; }
.mock-pin { position: absolute; transform: translate(-50%, -100%); }
.mock-note { position: absolute; right: 204px; bottom: var(--s-2); font-size: var(--fs-badge); color: var(--gray-600); pointer-events: none; white-space: nowrap; }
</style>
