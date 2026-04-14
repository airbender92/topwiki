import type { Router } from 'vue-router'
import { hasToken } from '@/utils/token'
import { useUserStore } from '@/store/modules/user'

const WHITE_LIST = ['/login']

export function setupRouterGuard(router: Router) {
  router.beforeEach(async (to, _from, next) => {
    // Whitelist pages
    if (WHITE_LIST.includes(to.path)) {
      // If already logged in, redirect to dashboard
      if (hasToken() && to.path === '/login') {
        next('/dashboard')
        return
      }
      next()
      return
    }

    // No token -> redirect to login
    if (!hasToken()) {
      next(`/login?redirect=${to.path}`)
      return
    }

    // Has token but no user info -> fetch user info
    const userStore = useUserStore()
    if (!userStore.userInfo) {
      try {
        await userStore.fetchUserInfo()
        next({ ...to, replace: true })
      } catch {
        // Token invalid, clear and redirect to login
        next(`/login?redirect=${to.path}`)
      }
      return
    }

    next()
  })
}
