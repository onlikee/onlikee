import { computed, ref } from 'vue'
import { defineStore } from 'pinia'
import type { UserInfo } from '@/modules/user/api/user'

export const useUserStore = defineStore('user', () => {
  const userInfo = ref<UserInfo | null>(null)
  const isLoggedIn = computed(() => userInfo.value !== null)

  const setUserInfo = (nextUserInfo: UserInfo) => {
    userInfo.value = nextUserInfo
  }

  const clearUserInfo = () => {
    userInfo.value = null
  }

  // 仅在服务端确认会话失效时删除标记，网络故障时允许下次刷新重试。
  const clearSession = () => {
    document.cookie = 'logged_in=; Max-Age=0; Path=/'
    clearUserInfo()
  }

  return {
    userInfo,
    isLoggedIn,
    setUserInfo,
    clearUserInfo,
    clearSession,
  }
})
