export interface User {
  id: string
  username: string
  email: string
  nickname: string
  avatar: string
  status: string
  roleIds: string[]
  lastLoginAt: string
  createdAt: string
  updatedAt: string
}

export interface UserInfoResponse {
  id: string
  username: string
  email: string
  nickname: string
  avatar: string
  status: string
  roleIds: string[]
  roles: string[]
  permissions: string[]
  lastLoginAt: string
  createdAt: string
}

export interface CreateUserRequest {
  username: string
  email: string
  password: string
  nickname?: string
  avatar?: string
  roleIds?: string[]
}

export interface UpdateUserRequest {
  email?: string
  nickname?: string
  avatar?: string
  roleIds?: string[]
  password?: string
}
