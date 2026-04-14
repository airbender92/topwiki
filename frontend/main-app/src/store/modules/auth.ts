import { defineStore } from 'pinia'
import { ref } from 'vue'
import { getAccessToken, getRefreshToken, setTokens, clearTokens } from '@/utils/token'
import { loginApi, logoutApi } from '@/api/auth'
import { useUserStore } from './user'
import type { LoginParams } from '@/types/auth'
import router from '@/router'

export const useAuthStore = defineStore('auth', () => {
  const accessToken = ref<string | null>(getAccessToken())
  const refreshToken = ref<string | null>(getRefreshToken())

  async function login(params: LoginParams) {
    const res = await loginApi(params)
    const data = res.data.data
    accessToken.value = data.accessToken
    refreshToken.value = data.refreshToken
    setTokens(data.accessToken, data.refreshToken)
  }

  async function logout() {
    try {
      await logoutApi(refreshToken.value)
    } catch {
      // Ignore logout API errors
    } finally {
      accessToken.value = null
      refreshToken.value = null
      clearTokens()
      const userStore = useUserStore()
      userStore.resetUser()
      router.push('/login')
    }
  }

  function updateTokens(newAccessToken: string, newRefreshToken: string) {
    accessToken.value = newAccessToken
    refreshToken.value = newRefreshToken
    setTokens(newAccessToken, newRefreshToken)
  }

  return {
    accessToken,
    refreshToken,
    login,
    logout,
    updateTokens
  }
})
