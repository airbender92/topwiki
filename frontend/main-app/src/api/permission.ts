import request from './request'
import type { Permission, CreatePermissionRequest, UpdatePermissionRequest } from '@/types/permission'

/**
 * 权限管理相关 API
 */
export const permissionApi = {
  /**
   * 获取权限列表
   */
  getPermissions: (params: {
    page: number
    size: number
    sort: string
    code?: string
    name?: string
  }) => {
    return request.get<{ data: { content: Permission[]; totalElements: number; totalPages: number } }>('/api/permissions', { params })
  },

  /**
   * 获取所有权限（无分页）
   */
  getAllPermissions: () => {
    return request.get<{ data: Permission[] }>('/api/permissions/all')
  },

  /**
   * 获取权限树
   */
  getPermissionTree: () => {
    return request.get<{ data: Permission[] }>('/api/permissions/tree')
  },

  /**
   * 获取权限详情
   */
  getPermissionById: (id: string) => {
    return request.get<{ data: Permission }>(`/api/permissions/${id}`)
  },

  /**
   * 创建权限
   */
  createPermission: (data: CreatePermissionRequest) => {
    return request.post<{ data: Permission }>('/api/permissions', data)
  },

  /**
   * 更新权限
   */
  updatePermission: (id: string, data: UpdatePermissionRequest) => {
    return request.put<{ data: Permission }>(`/api/permissions/${id}`, data)
  },

  /**
   * 删除权限
   */
  deletePermission: (id: string) => {
    return request.delete<{ message: string }>(`/api/permissions/${id}`)
  }
}
