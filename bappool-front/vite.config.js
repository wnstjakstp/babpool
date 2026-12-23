import { fileURLToPath, URL } from 'node:url'
import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

// 개발 서버(5173)로 들어온 /api, /uploads 요청을 스프링(8080)으로 넘긴다.
// 브라우저 입장에서는 같은 주소라서 세션 쿠키가 그대로 다니고 CORS 문제가 없다.
const dropOrigin = (proxy) => proxy.on('proxyReq', (req) => req.removeHeader('origin'))

export default defineConfig({
  plugins: [vue()],
  resolve: { alias: { '@': fileURLToPath(new URL('./src', import.meta.url)) } },
  server: {
    port: 5173,
    // 다른 PC에서 http://IP:5173 으로 접속하면 브라우저가 Origin: http://IP:5173 을 붙인다.
    // 스프링 CORS 는 localhost:5173 만 허용하므로 POST 가 403 이 된다.
    // 프록시를 거치는 요청은 같은 출처라 Origin 이 필요 없으니 지우고 넘긴다.
    proxy: {
      '/api': { target: 'http://localhost:8080', configure: dropOrigin },
      '/uploads': { target: 'http://localhost:8080', configure: dropOrigin },
    },
  },
})
