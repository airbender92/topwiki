import { createRouter, createWebHistory } from 'vue-router'
import type { RouteRecordRaw } from 'vue-router'
import { setupRouterGuard } from './guard'

const routes: RouteRecordRaw[] = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/LoginView.vue'),
    meta: { requiresAuth: false }
  },
  {
    path: '/',
    component: () => import('@/layout/MainLayout.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/DashboardView.vue'),
        meta: { title: 'Dashboard', requiresAuth: true }
      },
      {
        path: 'users',
        name: 'UserList',
        component: () => import('@/views/user/UserListView.vue'),
        meta: { title: '用户管理', requiresAuth: true }
      },
      {
        path: 'roles',
        name: 'RoleList',
        component: () => import('@/views/role/RoleListView.vue'),
        meta: { title: '角色管理', requiresAuth: true }
      },
      {
        path: 'permissions',
        name: 'PermissionList',
        component: () => import('@/views/permission/PermissionListView.vue'),
        meta: { title: '权限管理', requiresAuth: true }
      },
      {
        path: 'projects',
        name: 'ProjectList',
        component: () => import('@/views/project/ProjectListView.vue'),
        meta: { title: '项目管理', requiresAuth: true }
      },
      {
        path: 'sub-app',
        name: 'SubApp',
        component: () => import('@/views/sub-app/SubAppView.vue'),
        meta: { title: '子应用', requiresAuth: true }
      },
      {
        path: 'sub-app-1',
        name: 'SubAppDashboard',
        component: () => import('@/views/sub-app/SubAppView.vue'),
        meta: { title: '子应用 Dashboard', requiresAuth: true, isQiankun: true }
      }
    ]
  },
  {
    path: '/:pathMatch(.*)*',
    redirect: '/dashboard'
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

setupRouterGuard(router)

export default router
