export const fmtDate = (s) => (s ? String(s).slice(0, 10) : '')
export const fmtMonthDay = (s) => (s ? String(s).slice(5, 10).replace('-', '/') : '')
export const today = () => new Date().toISOString().slice(0, 10)
// 대표 사진이 없을 때 쓰는 부드러운 단색 배경
const TONES = ['#FBE3D0', '#F6E6D3', '#F8E1D8', '#F3E7DA', '#FCE8CF', '#EFE6DC', '#F7DFD0']
export const tone = (id) => TONES[(Number(id) || 0) % TONES.length]
