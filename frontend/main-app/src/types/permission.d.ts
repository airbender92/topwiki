export interface Permission {
  id: string
  code: string
  name: string
  description: string
  parentId: string
  level: number
  path: string
  component: string
  icon: string
  hidden: boolean
  sort: number
  childrenIds: string[]
  createdAt: string
  updatedAt: string
}

export interface CreatePermissionRequest {
  code: string
  name: string
  description?: string
  parentId?: string
  level: number
  path?: string
  component?: string
  icon?: string
  hidden?: boolean
  sort?: number
  childrenIds?: string[]
}

export interface UpdatePermissionRequest {
  name?: string
  description?: string
  parentId?: string
  level?: number
  path?: string
  component?: string
  icon?: string
  hidden?: boolean
  sort?: number
  childrenIds?: string[]
}
