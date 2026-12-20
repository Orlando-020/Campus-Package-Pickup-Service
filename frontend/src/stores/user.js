import { defineStore } from 'pinia'

import { getInfo, login as loginApi } from '@/api/user'

const TOKEN_KEY = 'token'
const USER_INFO_KEY = 'userInfo'
const ROLE_KEY = 'role'

function readStoredUserInfo() {
  const raw = localStorage.getItem(USER_INFO_KEY)
  if (!raw) {
    return null
  }
  try {
    return JSON.parse(raw)
  } catch {
    localStorage.removeItem(USER_INFO_KEY)
    return null
  }
}

export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem(TOKEN_KEY) || '',
    userInfo: readStoredUserInfo(),
    role: localStorage.getItem(ROLE_KEY) || '',
  }),

  getters: {
    isLoggedIn: (state) => Boolean(state.token),
    isAdmin: (state) => state.role === 'ADMIN',
    displayName: (state) => state.userInfo?.nickname || state.userInfo?.username || '用户',
  },

  actions: {
    /**
     * 把登录态同步写入 localStorage。
     */
    persistAuth() {
      if (this.token) {
        localStorage.setItem(TOKEN_KEY, this.token)
      } else {
        localStorage.removeItem(TOKEN_KEY)
      }
      if (this.userInfo) {
        localStorage.setItem(USER_INFO_KEY, JSON.stringify(this.userInfo))
      } else {
        localStorage.removeItem(USER_INFO_KEY)
      }
      localStorage.setItem(ROLE_KEY, this.role || '')
    },

    setUserInfo(userInfo) {
      this.userInfo = userInfo || null
      this.role = userInfo?.role || ''
      if (this.userInfo) {
        localStorage.setItem(USER_INFO_KEY, JSON.stringify(this.userInfo))
      } else {
        localStorage.removeItem(USER_INFO_KEY)
      }
      localStorage.setItem(ROLE_KEY, this.role)
    },

    /**
     * 登录：调用登录接口并持久化 token、用户信息、角色。
     */
    async login(loginForm) {
      const result = await loginApi(loginForm)
      const loginData = result?.data || {}
      if (!loginData.token) {
        throw new Error('登录响应缺少 token')
      }
      this.token = loginData.token
      this.userInfo = loginData.user || null
      this.role = loginData.user?.role || ''
      this.persistAuth()
      // 极端情况下登录响应未带用户信息，再补查一次
      if (!this.userInfo) {
        await this.getUserInfo()
      }
      return this.userInfo
    },

    /**
     * 查询并刷新当前用户信息（含角色、认证状态、信誉分等）。
     */
    async getUserInfo() {
      const result = await getInfo()
      this.setUserInfo(result?.data || null)
      return this.userInfo
    },

    /**
     * 退出登录：清空 Pinia 状态与 localStorage。
     */
    logout() {
      this.token = ''
      this.userInfo = null
      this.role = ''
      localStorage.removeItem(TOKEN_KEY)
      localStorage.removeItem(USER_INFO_KEY)
      localStorage.removeItem(ROLE_KEY)
    },
  },
})
