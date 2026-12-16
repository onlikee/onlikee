import router from '@/router'
import { useUserStore } from '@/stores/user'
import type { ApiResponse } from './types'

export const unwrapApiResponse = async <T>(payload: ApiResponse<T>): Promise<T> => {
  if (payload.code === 'OK') {
    return payload.data
  }

  if (payload.code === 'NOT_LOGIN' || payload.code === 'TOKEN_EXPIRED') {
    useUserStore().clearSession()

    // 恢复会话时首次导航尚未开始，直接读取当前地址，保留登录页的 OAuth 回调参数。
    if (window.location.pathname !== '/auth/login') {
      await router.replace({ path: '/auth/login', query: { return_to: window.location.href } })
    }
  }

  throw new Error(payload.message)
}
