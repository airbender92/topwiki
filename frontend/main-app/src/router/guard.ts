import type { Router } from 'vue-router'
import { hasToken, clearTokens } from '@/utils/token'
import { useUserStore } from '@/store/modules/user'

const WHITE_LIST = ['/login']

export function setupRouterGuard(router: Router) {
  let isFetchingUserInfo = false

  router.beforeEach(async (to, from, next) => {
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
    if (!userStore.userInfo && !isFetchingUserInfo) {
      isFetchingUserInfo = true
      try {
        await userStore.fetchUserInfo()
        isFetchingUserInfo = false
        // Successfully fetched user info, proceed to the target route
        next({ ...to, replace: true })
      } catch (error: any) {
        isFetchingUserInfo = false
        // Token is invalid or expired, clear tokens and redirect to login
        clearTokens()
        // Prevent infinite loop by checking if we're already redirecting to login
        if (from.path !== '/login') {
          next({ path: '/login', query: { redirect: to.path }, replace: true })
        } else {
          // Already on login page, stop the loop
          next(false)
        }
      }
      return
    }

    // If already fetching user info, wait a bit and retry
    if (!userStore.userInfo && isFetchingUserInfo) {
      // Wait for the fetch to complete
      setTimeout(() => {
        // Re-evaluate the guard after a short delay
        next({ ...to, replace: true })
      }, 100)
      return
    }

    // User info is already loaded, proceed
    next()
  })
}
