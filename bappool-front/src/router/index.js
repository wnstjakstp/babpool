import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

// 화면 설계서 번호와 1:1로 맞춘 라우트
const routes = [
  { path: '/', name: 'home', component: () => import('@/views/HomeMapView.vue'), meta: { full: true } },          // 01~03 홈(지도)
  { path: '/restaurants', name: 'list', component: () => import('@/views/RestaurantListView.vue') },               // 04 음식점 목록
  { path: '/restaurants/:id', name: 'detail', component: () => import('@/views/RestaurantDetailView.vue') },       // 05·06 상세·왜 이 점수
  { path: '/restaurants/:id/review', name: 'review-new', component: () => import('@/views/ReviewFormView.vue'), meta: { auth: true } },   // 07 후기 작성
  { path: '/reviews/:reviewId/edit', name: 'review-edit', component: () => import('@/views/ReviewFormView.vue'), meta: { auth: true } },  // 07 후기 수정
  { path: '/chat', name: 'chat', component: () => import('@/views/ChatView.vue'), meta: { full: true } },          // 08 AI 챗봇
  { path: '/me', name: 'me', component: () => import('@/views/MyPageView.vue'), meta: { auth: true } },            // 09 마이페이지
  { path: '/login', name: 'login', component: () => import('@/views/LoginView.vue'), meta: { guest: true } },      // 10 로그인
  { path: '/signup', name: 'signup', component: () => import('@/views/SignupView.vue'), meta: { guest: true } },   // 11 회원가입
  { path: '/:pathMatch(.*)*', name: 'notfound', component: () => import('@/views/NotFoundView.vue') },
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

export default router
