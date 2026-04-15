export interface Role {
  id: string
  code: string
  name: string
  description: string
  permissionIds: string[]
  isSystem: boolean
  createdAt: string
  updatedAt: string
}

export interface CreateRoleRequest {
  code: string
  name: string
  description?: string
  permissionIds?: string[]
  isSystem?: boolean
}

export interface UpdateRoleRequest {
  name?: string
  description?: string
  permissionIds?: string[]
}
