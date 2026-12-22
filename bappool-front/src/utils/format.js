export const fmtDate = (s) => (s ? String(s).slice(0, 10).replaceAll('-', '.') : '')
// 오늘 날짜 (사용자 컴퓨터 시간 기준). toISOString()은 UTC라서 오전 9시 전에는 어제가 나온다.
export const today = () => {
  const d = new Date()
  return [d.getFullYear(), String(d.getMonth() + 1).padStart(2, '0'), String(d.getDate()).padStart(2, '0')].join('-')
}
