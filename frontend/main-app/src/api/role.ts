import request from './request'
import type { Role, CreateRoleRequest, UpdateRoleRequest } from '@/types/role'

/**
 * 角色管理相关 API
 */
export const roleApi = {
  /**
   * 获取角色列表
   */
  getRoles: (params: {
    page: number
    size: number
    sort: string
    code?: string
    name?: string
  }) => {
    return request.get<{ data: { content: Role[]; totalElements: number; totalPages: number } }>('/api/roles', { params })
  },

  /**
   * 获取所有角色（无分页）
   */
  getAllRoles: () => {
    return request.get<{ data: Role[] }>('/api/roles/all')
  },

  /**
   * 获取角色详情
   */
  getRoleById: (id: string) => {
    return request.get<{ data: Role }>(`/api/roles/${id}`)
  },

  /**
   * 创建角色
   */
  createRole: (data: CreateRoleRequest) => {
    return request.post<{ data: Role }>('/api/roles', data)
  },

  /**
   * 更新角色
   */
  updateRole: (id: string, data: UpdateRoleRequest) => {
    return request.put<{ data: Role }>(`/api/roles/${id}`, data)
  },

  /**
   * 删除角色
   */
  deleteRole: (id: string) => {
    return request.delete<{ message: string }>(`/api/roles/${id}`)
  }
}
