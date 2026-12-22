import { defineStore } from 'pinia'
import { authApi } from '@/api'

export const useAuthStore = defineStore('auth', {
  state: () => ({ me: null, checked: false }),
  getters: {
    isLogin: (s) => !!s.me,
    isAdmin: (s) => s.me?.role === 'ADMIN',
  },
  actions: {
    async fetchMe() {
      try { this.me = await authApi.me() } catch { this.me = null }
      this.checked = true
    },
    async login(email, password) {
      this.me = await authApi.login({ email, password })
    },
    async logout() {
      try { await authApi.logout() } finally { this.me = null }
    },
  },
})
