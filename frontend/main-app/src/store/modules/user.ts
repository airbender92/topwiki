import { defineStore } from 'pinia'
import { ref } from 'vue'
import { getUserInfoApi } from '@/api/auth'
import type { UserInfoResponse } from '@/types/user'

export const useUserStore = defineStore('user', () => {
  const userInfo = ref<UserInfoResponse | null>(null)

  async function fetchUserInfo() {
    const res = await getUserInfoApi()
    userInfo.value = res.data.data
    return userInfo.value
  }

  function resetUser() {
    userInfo.value = null
  }

  return {
    userInfo,
    fetchUserInfo,
    resetUser
  }
})
