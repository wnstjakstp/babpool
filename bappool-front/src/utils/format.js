export const fmtDate = (s) => (s ? String(s).slice(0, 10).replaceAll('-', '.') : '')
// 오늘 날짜 (사용자 컴퓨터 시간 기준). toISOString()은 UTC라서 오전 9시 전에는 어제가 나온다.
export const today = () => {
  const d = new Date()
  return [d.getFullYear(), String(d.getMonth() + 1).padStart(2, '0'), String(d.getDate()).padStart(2, '0')].join('-')
}
// 아래 두 개는 아직 다듬지 않은 화면이 쓴다. 화면을 모두 Thumb 부품으로 옮기면 지운다.
export const fmtMonthDay = (s) => (s ? String(s).slice(5, 10).replace('-', '/') : '')
export const tone = (id) => `var(--thumb-${((Number(id) || 0) % 3) + 1})`
