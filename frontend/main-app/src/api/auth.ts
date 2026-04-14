import request from './request'
import type { ApiResponse, LoginParams, RegisterParams, TokenResponse } from '@/types/auth'
import type { UserInfo } from '@/types/user'

export function loginApi(data: LoginParams) {
  return request.post<ApiResponse<TokenResponse>>('/api/auth/login', data)
}

export function registerApi(data: RegisterParams) {
  return request.post<ApiResponse>('/api/auth/register', data)
}

export function refreshTokenApi(refreshToken: string) {
  return request.post<ApiResponse<TokenResponse>>('/api/auth/refresh', { refreshToken })
}

export function logoutApi(refreshToken: string | null) {
  return request.post<ApiResponse>('/api/auth/logout', { refreshToken })
}

export function getUserInfoApi() {
  return request.get<ApiResponse<UserInfo>>('/api/auth/me')
}
