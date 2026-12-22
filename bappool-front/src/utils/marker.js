import { gradeOf, scoreText } from './score'
// 지도 위 점수 핀 HTML. 카카오 CustomOverlay와 목업 지도가 같이 쓴다. (스타일은 main.css 의 .pin)
export function markerHtml(r, { selected = false, label = '' } = {}) {
  const g = gradeOf(r)
  const txt = g === 'HONOR' ? `★ ${scoreText(r)}` : scoreText(r)
  const name = label ? `<span class="pin-name">${label}</span>` : ''
  return `<div class="pin ${g} ${selected ? 'selected' : ''}"><div class="pin-body">${txt}${name}</div><div class="pin-tail-wrap"><div class="tail"></div></div></div>`
}
