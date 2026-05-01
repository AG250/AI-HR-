import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { authApi } from '../api'
import type { LoginRequest, RegisterRequest, ChangePasswordRequest } from '../types'

export const useUserStore = defineStore('user', () => {
  const token = ref<string | null>(localStorage.getItem('token'))
  const username = ref<string | null>(localStorage.getItem('username'))
  const userId = ref<number | null>(localStorage.getItem('userId') ? Number(localStorage.getItem('userId')) : null)

  const isLoggedIn = computed(() => !!token.value)

  const setToken = (newToken: string) => {
    token.value = newToken
    localStorage.setItem('token', newToken)
  }

  const setUserInfo = (name: string, id: number) => {
    username.value = name
    userId.value = id
    localStorage.setItem('username', name)
    localStorage.setItem('userId', id.toString())
  }

  const clearUserInfo = () => {
    token.value = null
    username.value = null
    userId.value = null
    localStorage.removeItem('token')
    localStorage.removeItem('username')
    localStorage.removeItem('userId')
  }

  const login = async (credentials: LoginRequest) => {
    try {
      const response = await authApi.login(credentials)
      if (response.code === 1 && response.data) {
        const tokenValue = response.data.token || Object.values(response.data)[0] as string
        setToken(tokenValue)
        setUserInfo(credentials.username, 0)
        return { success: true }
      }
      return { success: false, message: response.message }
    } catch (error: any) {
      return { success: false, message: error.message || '登录失败' }
    }
  }

  const register = async (data: RegisterRequest) => {
    try {
      const response = await authApi.register(data)
      if (response.code === 1) {
        return { success: true }
      }
      return { success: false, message: response.message }
    } catch (error: any) {
      return { success: false, message: error.message || '注册失败' }
    }
  }

  const logout = async () => {
    try {
      await authApi.logout()
    } catch (error) {
      console.error('退出登录失败:', error)
    } finally {
      clearUserInfo()
    }
  }

  const changePassword = async (data: ChangePasswordRequest) => {
    try {
      const response = await authApi.changePassword(data)
      if (response.code === 1) {
        return { success: true }
      }
      return { success: false, message: response.message }
    } catch (error: any) {
      return { success: false, message: error.message || '修改密码失败' }
    }
  }

  return {
    token,
    username,
    userId,
    isLoggedIn,
    login,
    register,
    logout,
    changePassword
  }
})
