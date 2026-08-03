import { defineStore } from 'pinia'
import { loginApi, getUserInfoApi } from '@/api/auth'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('gm_token') || '',
    userInfo: JSON.parse(localStorage.getItem('gm_user') || 'null')
  }),
  getters: {
    isAdmin: (state) => state.userInfo?.role === 'ADMIN'
  },
  actions: {
    async login(form) {
      const data = await loginApi(form)
      this.token = data.token
      this.userInfo = data.user
      localStorage.setItem('gm_token', data.token)
      localStorage.setItem('gm_user', JSON.stringify(data.user))
    },
    async refreshUserInfo() {
      this.userInfo = await getUserInfoApi()
      localStorage.setItem('gm_user', JSON.stringify(this.userInfo))
    },
    logout() {
      this.token = ''
      this.userInfo = null
      localStorage.removeItem('gm_token')
      localStorage.removeItem('gm_user')
    }
  }
})
