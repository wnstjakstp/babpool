import { gradeOf, scoreText } from './score'
const esc = (s) => String(s).replace(/[&<>"']/g, (c) => `&#${c.charCodeAt(0)};`)
// 지도 위 점수 핀 HTML. 카카오 CustomOverlay와 샘플 지도가 같이 쓴다. (스타일은 main.css 의 .pin)
// label: { no: 1, name: '스시 하루' } → 순위 번호와 가게 이름을 점수 앞에 붙인다 (챗봇)
export function markerHtml(r, { selected = false, label = null } = {}) {
  const lead = label ? `<span class="pin-no">${Number(label.no)}</span><span class="pin-name">${esc(label.name)}</span>` : ''
  return `<div class="pin ${gradeOf(r)} ${selected ? 'selected' : ''}"><div class="pin-body">${lead}<span>${scoreText(r)}</span></div></div>`
}
