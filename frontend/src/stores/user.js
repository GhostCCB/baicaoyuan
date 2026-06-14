import { defineStore } from 'pinia'
import { ref } from 'vue'
import { login as apiLogin, logout as apiLogout, getCurrentUser } from '@/api/auth'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const userInfo = ref(null)
  const roles = ref([])

  /**
   * 登录
   */
  async function login(username, password, captcha, captchaId) {
    const res = await apiLogin({ username, password, captcha, captchaId })
    token.value = res.data.token
    localStorage.setItem('token', res.data.token)
    userInfo.value = res.data.userInfo
    roles.value = res.data.roles || (res.data.userInfo?.role ? [res.data.userInfo.role] : [])
    return res
  }

  /**
   * 退出登录
   */
  async function logout() {
    try {
      await apiLogout()
    } finally {
      token.value = ''
      userInfo.value = null
      roles.value = []
      localStorage.removeItem('token')
    }
  }

  /**
   * 获取当前用户信息
   */
  async function fetchUserInfo() {
    if (!token.value) return null
    try {
      const res = await getCurrentUser()
      userInfo.value = res.data
      roles.value = res.data.roles || (res.data.role ? [res.data.role] : [])
      return res.data
    } catch {
      token.value = ''
      userInfo.value = null
      roles.value = []
      localStorage.removeItem('token')
      return null
    }
  }

  /**
   * 检查是否有指定角色
   */
  function hasRole(role) {
    return roles.value.includes(role)
  }

  /**
   * 检查是否包含任一角色
   */
  function hasAnyRole(...roleList) {
    return roleList.some(role => roles.value.includes(role))
  }

  /**
   * 初始化 - 从本地恢复登录状态
   */
  function init() {
    if (token.value) {
      return fetchUserInfo()
    }
    return Promise.resolve(null)
  }

  return {
    token,
    userInfo,
    roles,
    login,
    logout,
    fetchUserInfo,
    hasRole,
    hasAnyRole,
    init,
  }
})
