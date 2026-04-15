import request from './request'
import type { Project, CreateProjectRequest, UpdateProjectRequest } from '@/types/project'

/**
 * 项目管理相关 API
 */
export const projectApi = {
  /**
   * 获取项目列表
   */
  getProjects: (params: {
    page: number
    size: number
    sort: string
    code?: string
    name?: string
  }) => {
    return request.get<{ data: { content: Project[]; totalElements: number; totalPages: number } }>('/api/projects', { params })
  },

  /**
   * 获取所有启用的项目
   */
  getAllEnabledProjects: () => {
    return request.get<{ data: Project[] }>('/api/projects/enabled')
  },

  /**
   * 获取项目详情
   */
  getProjectById: (id: string) => {
    return request.get<{ data: Project }>(`/api/projects/${id}`)
  },

  /**
   * 创建项目
   */
  createProject: (data: CreateProjectRequest) => {
    return request.post<{ data: Project }>('/api/projects', data)
  },

  /**
   * 更新项目
   */
  updateProject: (id: string, data: UpdateProjectRequest) => {
    return request.put<{ data: Project }>(`/api/projects/${id}`, data)
  },

  /**
   * 删除项目
   */
  deleteProject: (id: string) => {
    return request.delete<{ message: string }>(`/api/projects/${id}`)
  }
}
