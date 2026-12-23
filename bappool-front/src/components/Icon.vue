<script setup>
// 선 아이콘 모음 (24x24, stroke). <Icon name="search" :size="18" />
defineProps({ name: { type: String, required: true }, size: { type: [Number, String], default: 20 }, stroke: { type: Number, default: 1.9 } })
const P = {
  search: '<circle cx="11" cy="11" r="7"/><path d="M20 20l-3.5-3.5"/>',
  pin: '<path d="M12 21s-7-6.2-7-11.5A7 7 0 0 1 19 9.5C19 14.8 12 21 12 21z"/><circle cx="12" cy="9.5" r="2.5"/>',
  locate: '<circle cx="12" cy="12" r="7"/><circle cx="12" cy="12" r="2.5"/><path d="M12 2v3M12 19v3M2 12h3M19 12h3"/>',
  heart: '<path d="M12 20s-7-4.4-7-10a4 4 0 0 1 7-2.6A4 4 0 0 1 19 10c0 5.6-7 10-7 10z"/>',
  spark: '<path d="M12 3l1.8 5.2L19 10l-5.2 1.8L12 17l-1.8-5.2L5 10l5.2-1.8z"/><path d="M19 15l.6 1.6 1.6.6-1.6.6-.6 1.6-.6-1.6-1.6-.6 1.6-.6z"/>',
  user: '<circle cx="12" cy="8" r="4"/><path d="M4 21a8 8 0 0 1 16 0"/>',
  clock: '<circle cx="12" cy="12" r="8.5"/><path d="M12 7.5V12l3 2"/>',
  phone: '<path d="M5 4h3l2 5-2.5 1.5a11 11 0 0 0 6 6L15 14l5 2v3a2 2 0 0 1-2 2A16 16 0 0 1 3 6a2 2 0 0 1 2-2z"/>',
  plus: '<path d="M12 5v14M5 12h14"/>', minus: '<path d="M5 12h14"/>', x: '<path d="M6 6l12 12M18 6L6 18"/>',
  chev: '<path d="M9 6l6 6-6 6"/>', chevLeft: '<path d="M15 6l-6 6 6 6"/>', down: '<path d="M6 9l6 6 6-6"/>',
  refresh: '<path d="M20 12a8 8 0 1 1-2.3-5.6M20 4v5h-5"/>',
  photo: '<rect x="3" y="5" width="18" height="14" rx="3"/><circle cx="9" cy="10" r="1.8"/><path d="M21 16l-5-5-8 8"/>',
  thumb: '<path d="M7 11v9H4v-9zM7 11l4-7a2 2 0 0 1 3 2l-1 4h5a2 2 0 0 1 2 2.3l-1.2 6A2 2 0 0 1 16.8 20H7"/>',
  flag: '<path d="M5 21V4h11l-2 4 2 4H5"/>',
  share: '<circle cx="18" cy="5" r="2.5"/><circle cx="6" cy="12" r="2.5"/><circle cx="18" cy="19" r="2.5"/><path d="M8.2 10.8l7.6-4.4M8.2 13.2l7.6 4.4"/>',
  edit: '<path d="M4 20h4L19 9l-4-4L4 16z"/>', trash: '<path d="M4 7h16M9 7V4h6v3M6 7l1 13h10l1-13"/>',
  info: '<circle cx="12" cy="12" r="9"/><path d="M12 11v5M12 8h.01"/>',
  send: '<path d="M4 12l16-8-6 16-2.5-6.5z"/>',
  shield: '<path d="M12 3l7 3v6c0 4.5-3 7.5-7 9-4-1.5-7-4.5-7-9V6z"/><path d="M9 12l2 2 4-4"/>',
  mail: '<rect x="3" y="5" width="18" height="14" rx="3"/><path d="M4 7l8 6 8-6"/>',
  lock: '<rect x="5" y="10" width="14" height="10" rx="3"/><path d="M8 10V7a4 4 0 0 1 8 0v3"/>',
  logout: '<path d="M15 4h4v16h-4M10 8l-4 4 4 4M6 12h10"/>',
  map: '<path d="M9 4l-6 2v14l6-2 6 2 6-2V4l-6 2z"/><path d="M9 4v14M15 6v14"/>',
  list: '<path d="M8 6h12M8 12h12M8 18h12M4 6h.01M4 12h.01M4 18h.01"/>',
  filter: '<path d="M4 6h16M7 12h10M10 18h4"/>',
  alert: '<circle cx="12" cy="12" r="9"/><path d="M12 7.5v5.5M12 16.2h.01"/>',
  // 카테고리 아이콘: cat1 한식 ~ cat9 기타 (categoryId 순서)
  cat1: '<path d="M3 12h18a9 9 0 0 1-18 0z"/><path d="M6 12a6 5 0 0 1 12 0"/>',
  cat2: '<rect x="4" y="12" width="16" height="6" rx="3"/><path d="M3.5 12c1-4 4-5.5 8.5-5.5s7.5 1.5 8.5 5.5zM9.5 7l-1 5M14.5 6.8l-1 5.2"/>',
  cat3: '<path d="M3 16c0-5 4-9 9-9s9 4 9 9c0 1.4-.8 2-2 2H5c-1.200 0-2-.6-2-2z"/><path d="M12 7v4M8 8.300l1.200 3.500M16 8.300l-1.200 3.500"/>',
  cat4: '<path d="M7 11v10M4 3v5a3 3 0 0 0 6 0V3M7 3v8M17 21V3c-2.500 1-4 4-4 9h4"/>',
  cat5: '<path d="M3 12h18a9 9 0 0 1-18 0zM8 12l9-9M12.500 12L20 5"/>',
  cat6: '<path d="M12 2v2.500M12 19.500V22"/><circle cx="12" cy="7" r="2.500"/><circle cx="12" cy="12" r="2.500"/><circle cx="12" cy="17" r="2.500"/>',
  cat7: '<path d="M5 9h12v6a5 5 0 0 1-5 5h-2a5 5 0 0 1-5-5zM17 10h1.500a2.500 2.500 0 0 1 0 5H17M9 3v3M13 3v3"/>',
  cat8: '<path d="M6 9h10v10a2 2 0 0 1-2 2H8a2 2 0 0 1-2-2zM16 11h2a2 2 0 0 1 2 2v2a2 2 0 0 1-2 2h-2M6 9a2.500 2.500 0 0 1 1-4.500 4 4 0 0 1 7.500.5A2 2 0 0 1 16 9M11 13v4"/>',
  cat9: '<path d="M6 18C4 10 10 5 20 5c0 10-5 15-14 13zM4 21c1.500-5 5-8.500 10-10.500"/>',
  bowl: '<path d="M3 11h18a9 9 0 0 1-18 0z"/><path d="M8 7c0-1.5 1-2 1-3M12 7c0-1.5 1-2 1-3M16 7c0-1.5 1-2 1-3"/>',
}
</script>
<template>
  <svg :width="size" :height="size" viewBox="0 0 24 24" fill="none" stroke="currentColor" :stroke-width="stroke"
       stroke-linecap="round" stroke-linejoin="round" aria-hidden="true" style="flex:none;display:block" v-html="P[name]" />
</template>
