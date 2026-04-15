import request from './request'
import type { User, CreateUserRequest, UpdateUserRequest } from '@/types/user'

/**
 * 用户管理相关 API
 */
export const userApi = {
  /**
   * 获取用户列表
   */
  getUsers: (params: {
    page: number
    size: number
    sort: string
    username?: string
    email?: string
  }) => {
    return request.get<{ data: { content: User[]; totalElements: number; totalPages: number } }>('/api/users', { params })
  },

  /**
   * 获取用户详情
   */
  getUserById: (id: string) => {
    return request.get<{ data: User }>(`/api/users/${id}`)
  },

  /**
   * 创建用户
   */
  createUser: (data: CreateUserRequest) => {
    return request.post<{ data: User }>('/api/users', data)
  },

  /**
   * 更新用户
   */
  updateUser: (id: string, data: UpdateUserRequest) => {
    return request.put<{ data: User }>(`/api/users/${id}`, data)
  },

  /**
   * 删除用户
   */
  deleteUser: (id: string) => {
    return request.delete<{ message: string }>(`/api/users/${id}`)
  }
}
