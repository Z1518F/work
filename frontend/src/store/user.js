import { defineStore } from 'pinia'
import { login as loginApi, logout as logoutApi, getMe } from '@/api/auth'

function readUser() {
  try {
    return JSON.parse(localStorage.getItem('user') || 'null')
  } catch (e) {
    return null
  }
}

export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('token') || '',
    user: readUser(),
    roles: [],
    permissions: []
  }),
  getters: {
    isLogin: (state) => !!state.token
  },
  actions: {
    async login(form) {
      const data = await loginApi(form)
      this.token = data.token
      this.user = data.user
      this.roles = data.roles || []
      this.permissions = data.permissions || []
      localStorage.setItem('token', data.token)
      localStorage.setItem('user', JSON.stringify(data.user))
    },
    // 刷新页面或路由跳转时调用 /api/auth/me 重新拉取角色与权限，保证权限修改后即时生效
    async fetchMe() {
      const data = await getMe()
      this.user = data.user
      this.roles = data.roles || []
      this.permissions = data.permissions || []
      localStorage.setItem('user', JSON.stringify(data.user))
    },
    hasPerm(perm) {
      return this.permissions.includes(perm)
    },
    hasAny(perms) {
      return perms.some((p) => this.permissions.includes(p))
    },
    clear() {
      this.token = ''
      this.user = null
      this.roles = []
      this.permissions = []
      localStorage.removeItem('token')
      localStorage.removeItem('user')
    },
    async logout() {
      try {
        await logoutApi()
      } catch (e) {
        // 令牌已失效时忽略退出接口错误，前端仍然清理本地状态
      }
      this.clear()
    }
  }
})
