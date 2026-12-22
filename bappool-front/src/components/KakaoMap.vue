<script setup>
// 홈·챗봇·상세에서 쓰는 지도.
// - VITE_KAKAO_MAP_KEY 가 있으면 실제 카카오맵 + CustomOverlay 점수 핀
// - 키가 없으면 같은 동작(드래그·줌·범위 이벤트)을 하는 목업 지도
import { ref, watch, onMounted, onBeforeUnmount, computed, nextTick } from 'vue'
import { loadKakao, KAKAO_KEY } from '@/composables/kakaoLoader'
import { markerHtml } from '@/utils/marker'

const props = defineProps({
  restaurants: { type: Array, default: () => [] },
  selectedId: { type: Number, default: null },
  center: { type: Object, default: () => ({ lat: 37.4979, lng: 127.0276 }) }, // 강남역
  level: { type: Number, default: 5 },
  labels: { type: Object, default: null }, // { [restaurantId]: '1 을지 돈카츠' }
  interactive: { type: Boolean, default: true },
})
const emit = defineEmits(['bounds', 'select', 'ready'])
const el = ref(null)
const mode = ref(KAKAO_KEY ? 'loading' : 'mock')

/* ---------------- 카카오 모드 ---------------- */
let map = null, kakao = null, overlays = [], idleTimer = null
function emitBounds() {
  const b = map.getBounds(), sw = b.getSouthWest(), ne = b.getNorthEast()
  emit('bounds', { swLat: sw.getLat(), swLng: sw.getLng(), neLat: ne.getLat(), neLng: ne.getLng(), level: map.getLevel() })
}
function drawKakao() {
  overlays.forEach((o) => o.setMap(null))
  overlays = props.restaurants.map((r) => {
    const div = document.createElement('div')
    div.innerHTML = markerHtml(r, { selected: r.restaurantId === props.selectedId, label: props.labels?.[r.restaurantId] })
    div.firstChild.addEventListener('click', () => emit('select', r.restaurantId))
    const o = new kakao.maps.CustomOverlay({ position: new kakao.maps.LatLng(r.lat, r.lng), content: div.firstChild, yAnchor: 1, zIndex: r.restaurantId === props.selectedId ? 10 : 1 })
    o.setMap(map)
    return o
  })
}
async function initKakao() {
  try {
    kakao = await loadKakao()
    map = new kakao.maps.Map(el.value, { center: new kakao.maps.LatLng(props.center.lat, props.center.lng), level: props.level, draggable: props.interactive, scrollwheel: props.interactive })
    kakao.maps.event.addListener(map, 'idle', () => { clearTimeout(idleTimer); idleTimer = setTimeout(emitBounds, 300) })
    mode.value = 'kakao'
    drawKakao(); emitBounds(); emit('ready')
  } catch {
    mode.value = 'mock' // 키가 틀렸거나 도메인 미등록이면 목업으로
    await nextTick(); initMock()
  }
}

/* ---------------- 목업 모드 ---------------- */
const size = ref({ w: 800, h: 600 })
const bounds = ref(null)
const pan = ref({ x: 0, y: 0 })
const SPAN = (lv) => ({ lat: 0.024 * 2 ** (lv - 5), lng: 0.032 * 2 ** (lv - 5) })
let mockLevel = props.level, ro = null, drag = null
function setCenter(lat, lng, lv = mockLevel) {
  mockLevel = lv
  const s = SPAN(lv), ratio = size.value.w / size.value.h
  const lngSpan = s.lat * ratio * 1.26
  bounds.value = { swLat: lat - s.lat / 2, neLat: lat + s.lat / 2, swLng: lng - lngSpan / 2, neLng: lng + lngSpan / 2, level: lv }
}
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
  ro = new ResizeObserver(([e]) => { size.value = { w: e.contentRect.width, h: e.contentRect.height } })
  ro.observe(el.value)
}
function down(e) { if (!props.interactive || e.target.closest('.pin')) return; drag = { x: e.clientX, y: e.clientY, b: { ...bounds.value } }; el.value.setPointerCapture(e.pointerId) }
function move(e) {
  if (!drag) return
  const dx = e.clientX - drag.x, dy = e.clientY - drag.y, b = drag.b
  const lngPer = (b.neLng - b.swLng) / size.value.w, latPer = (b.neLat - b.swLat) / size.value.h
  bounds.value = { ...b, swLng: b.swLng - dx * lngPer, neLng: b.neLng - dx * lngPer, swLat: b.swLat + dy * latPer, neLat: b.neLat + dy * latPer }
  pan.value = { x: pan.value.x + e.movementX, y: pan.value.y + e.movementY }
}
function up() { if (drag) { drag = null; emit('bounds', { ...bounds.value }) } }
function zoom(d) {
  const b = bounds.value; const lat = (b.swLat + b.neLat) / 2, lng = (b.swLng + b.neLng) / 2
  setCenter(lat, lng, Math.min(9, Math.max(2, mockLevel + d))); emit('bounds', { ...bounds.value })
}

/* ---------------- 공통 ---------------- */
function panTo(lat, lng, lv) {
  if (mode.value === 'kakao') { if (lv) map.setLevel(lv); map.panTo(new kakao.maps.LatLng(lat, lng)) }
  else if (bounds.value) { setCenter(lat, lng, lv || mockLevel); emit('bounds', { ...bounds.value }) }
}
function zoomBy(d) { if (mode.value === 'kakao') map.setLevel(map.getLevel() + d, { animate: true }); else zoom(d) }
defineExpose({ panTo, zoomBy })

watch(() => [props.restaurants, props.selectedId, props.labels], () => { if (mode.value === 'kakao') drawKakao() }, { deep: false })
onMounted(() => (KAKAO_KEY ? initKakao() : initMock()))
onBeforeUnmount(() => { ro?.disconnect(); overlays.forEach((o) => o.setMap(null)) })
</script>

<template>
  <div class="map-wrap">
    <div ref="el" class="map" :class="mode" @pointerdown="down" @pointermove="move" @pointerup="up" @pointercancel="up"
         :style="mode === 'mock' ? { backgroundPosition: `${pan.x}px ${pan.y}px, ${pan.x}px ${pan.y}px, ${pan.x * 1}px ${pan.y}px, ${pan.x}px ${pan.y}px, 0 0` } : null">
      <template v-if="mode === 'mock'">
        <div v-for="p in mockPins" :key="p.r.restaurantId" class="mock-pin" :style="{ left: p.x + 'px', top: p.y + 'px', zIndex: p.r.restaurantId === selectedId ? 10 : 1 }"
             @click.stop="emit('select', p.r.restaurantId)"
             v-html="markerHtml(p.r, { selected: p.r.restaurantId === selectedId, label: labels?.[p.r.restaurantId] })" />
      </template>
    </div>
    <div v-if="mode === 'mock' && interactive" class="mock-note">목업 지도 · .env.local 에 카카오 JavaScript 키를 넣으면 실제 지도로 바뀌어요</div>
    <slot :zoom-by="zoomBy" />
  </div>
</template>

<style scoped>
.map-wrap { position: relative; width: 100%; height: 100%; overflow: hidden; }
.map { width: 100%; height: 100%; }
.map.mock {
  position: relative; cursor: grab; touch-action: none; user-select: none;
  background-color: #f4f3ef;
  background-image:
    repeating-linear-gradient(90deg, transparent 0 218px, #fff 218px 226px, transparent 226px 240px),
    repeating-linear-gradient(0deg, transparent 0 168px, #fff 168px 176px, transparent 176px 190px),
    repeating-linear-gradient(90deg, transparent 0 58px, #faf9f6 58px 61px),
    repeating-linear-gradient(0deg, transparent 0 46px, #faf9f6 46px 49px),
    radial-gradient(ellipse 420px 260px at 72% 20%, #e1eed8 60%, transparent 61%);
}
.map.mock:active { cursor: grabbing; }
.mock-pin { position: absolute; transform: translate(-50%, -100%); }
.mock-note { position: absolute; left: 50%; top: 72px; transform: translateX(-50%); font-size: 12px; color: var(--gray-600); background: rgba(255,255,255,.9); padding: 6px 12px; border-radius: 999px; pointer-events: none; white-space: nowrap; }
</style>
