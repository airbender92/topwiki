import type { App } from 'vue'
import { useUserStore } from '@/store/modules/user'

/**
 * 权限指令
 * 使用方式: v-permission="'permission_code'"
 * 或: v-permission="['permission_code1', 'permission_code2']"
 */
export const setupPermissionDirective = (app: App) => {
  app.directive('permission', {
    mounted(el: HTMLElement, binding: { value: string | string[] }) {
      const userStore = useUserStore()
      const permissions = userStore.userInfo?.permissions || []
      
      let hasPermission = false
      if (typeof binding.value === 'string') {
        hasPermission = permissions.includes(binding.value)
      } else if (Array.isArray(binding.value)) {
        hasPermission = binding.value.some(permission => permissions.includes(permission))
      }
      
      if (!hasPermission) {
        el.style.display = 'none'
      }
    },
    updated(el: HTMLElement, binding: { value: string | string[] }) {
      const userStore = useUserStore()
      const permissions = userStore.userInfo?.permissions || []
      
      let hasPermission = false
      if (typeof binding.value === 'string') {
        hasPermission = permissions.includes(binding.value)
      } else if (Array.isArray(binding.value)) {
        hasPermission = binding.value.some(permission => permissions.includes(permission))
      }
      
      if (!hasPermission) {
        el.style.display = 'none'
      } else {
        el.style.display = ''
      }
    }
  })
}
