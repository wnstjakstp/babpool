import axios from 'axios'
import { mockAdapter } from './mock/server'

// VITE_USE_MOCK=true 이면 요청이 네트워크로 나가지 않고 브라우저 안의 가짜 서버(mock/server.js)가 응답한다.
// false 이면 vite 프록시를 거쳐 스프링(8080)으로 간다. 화면 코드는 둘 다 똑같다.
export const USE_MOCK = import.meta.env.VITE_USE_MOCK !== 'false'

const http = axios.create({
  baseURL: '/api',
  withCredentials: true, // 세션 쿠키(JSESSIONID)를 같이 보낸다
  timeout: 20000,
  ...(USE_MOCK ? { adapter: mockAdapter } : {}),
})

// 응답은 data만 꺼내고, 오류는 백엔드 ErrorResponse 모양 { code, message, fieldErrors } 로 통일한다.
http.interceptors.response.use(
  (res) => res.data,
  (err) => {
    const body = err.response?.data ?? { code: 'NETWORK', message: '서버에 연결할 수 없어요. 스프링 서버가 켜져 있는지 확인해 주세요.' }
    return Promise.reject({ status: err.response?.status, ...body })
  },
)

export default http
