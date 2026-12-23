import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

// 화면 설계서 번호와 1:1로 맞춘 라우트
const routes = [
  { path: '/', name: 'home', component: () => import('@/views/HomeMapView.vue'), meta: { title: '맛집 지도', full: true } },          // 01~03 홈(지도)
  { path: '/restaurants', name: 'list', component: () => import('@/views/RestaurantListView.vue'), meta: { title: '음식점 목록' } },               // 04 음식점 목록
  { path: '/restaurants/:id', name: 'detail', component: () => import('@/views/RestaurantDetailView.vue'), meta: { title: '음식점 상세' } },       // 05·06 상세·왜 이 점수
  { path: '/restaurants/:id/review', name: 'review-new', component: () => import('@/views/ReviewFormView.vue'), meta: { title: '후기 쓰기', auth: true } },   // 07 후기 작성
  { path: '/reviews/:reviewId/edit', name: 'review-edit', component: () => import('@/views/ReviewFormView.vue'), meta: { title: '후기 수정', auth: true } },  // 07 후기 수정
  { path: '/chat', name: 'chat', component: () => import('@/views/ChatView.vue'), meta: { title: 'AI 챗봇', full: true } },          // 08 AI 챗봇
  { path: '/me', name: 'me', component: () => import('@/views/MyPageView.vue'), meta: { title: '마이페이지', auth: true } },            // 09 마이페이지
  { path: '/login', name: 'login', component: () => import('@/views/LoginView.vue'), meta: { title: '로그인', guest: true } },      // 10 로그인
  { path: '/signup', name: 'signup', component: () => import('@/views/SignupView.vue'), meta: { title: '회원가입', guest: true } },   // 11 회원가입
  { path: '/:pathMatch(.*)*', name: 'notfound', component: () => import('@/views/NotFoundView.vue'), meta: { title: '페이지를 찾을 수 없어요' } },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior: () => ({ top: 0 }),
})

// 로그인 필요한 화면은 로그인 페이지로 보내고, 로그인 후 원래 화면으로 돌아오게 한다.
router.beforeEach(async (to) => {
  const auth = useAuthStore()
  if (!auth.checked) await auth.fetchMe()
  if (to.meta.auth && !auth.me) return { name: 'login', query: { redirect: to.fullPath } }
  if (to.meta.guest && auth.me) return { name: 'home' }
})

// 브라우저 탭 제목. 상세 화면은 가게 이름을 받은 뒤 스스로 바꾼다
router.afterEach((to) => { document.title = `${to.meta.title} · 밥풀` })

export default router
