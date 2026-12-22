// 카카오맵 JavaScript SDK를 한 번만 불러온다. 키는 .env.local 의 VITE_KAKAO_MAP_KEY
let promise = null
export const KAKAO_KEY = import.meta.env.VITE_KAKAO_MAP_KEY || ''

export function loadKakao() {
  if (!KAKAO_KEY) return Promise.reject(new Error('NO_KEY'))
  if (window.kakao?.maps?.LatLng) return Promise.resolve(window.kakao)
  if (promise) return promise
  promise = new Promise((resolve, reject) => {
    const s = document.createElement('script')
    s.src = `https://dapi.kakao.com/v2/maps/sdk.js?appkey=${KAKAO_KEY}&autoload=false`
    s.onload = () => window.kakao.maps.load(() => resolve(window.kakao))
    s.onerror = () => { promise = null; reject(new Error('LOAD_FAIL')) }
    document.head.appendChild(s)
  })
  return promise
}
