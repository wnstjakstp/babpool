import { fileURLToPath, URL } from 'node:url'
import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

// 개발 서버(5173)로 들어온 /api, /uploads 요청을 스프링(8080)으로 넘긴다.
// 브라우저 입장에서는 같은 주소라서 세션 쿠키가 그대로 다니고 CORS 문제가 없다.
export default defineConfig({
  plugins: [vue()],
  resolve: { alias: { '@': fileURLToPath(new URL('./src', import.meta.url)) } },
  server: {
    port: 5173,
    proxy: {
      '/api': 'http://localhost:8080',
      '/uploads': 'http://localhost:8080',
    },
  },
})
