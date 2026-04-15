import axios from 'axios'
import type { AxiosInstance, InternalAxiosRequestConfig, AxiosResponse } from 'axios'
import { getAccessToken, getRefreshToken, setTokens, clearTokens } from '@/utils/token'
import type { ApiResponse } from '@/types/auth'
import router from '@/router'

const service: AxiosInstance = axios.create({
  baseURL: '',
  timeout: 15000
})

// Request interceptor: attach access token
service.interceptors.request.use(
  (config: InternalAxiosRequestConfig) => {
    const token = getAccessToken()
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  (error) => Promise.reject(error)
)

// Response interceptor: handle 401 + token refresh
let isRefreshing = false
let failedQueue: Array<{
  resolve: (token: string) => void
  reject: (error: any) => void
}> = []

function processQueue(error: any, token: string | null = null) {
  failedQueue.forEach((promise) => {
    if (error) {
      promise.reject(error)
    } else {
      promise.resolve(token!)
    }
  })
  failedQueue = []
}

service.interceptors.response.use(
  (response: AxiosResponse<ApiResponse>) => {
    const res = response.data
    if (res.code !== 200) {
      return Promise.reject(new Error(res.message || 'Request failed'))
    }
    return response
  },
  async (error) => {
    const originalRequest = error.config

    // Skip auto-refresh for /api/auth/me endpoint, let router guard handle it
    if (originalRequest.url === '/api/auth/me') {
      return Promise.reject(error)
    }

    if (error.response?.status === 401 && !originalRequest._retry) {
      if (isRefreshing) {
        // Queue the request while refreshing
        return new Promise((resolve, reject) => {
          failedQueue.push({
            resolve: (token: string) => {
              originalRequest.headers.Authorization = `Bearer ${token}`
              resolve(service(originalRequest))
            },
            reject
          })
        })
      }

      originalRequest._retry = true
      isRefreshing = true

      const refreshToken = getRefreshToken()
      if (!refreshToken) {
        clearTokens()
        router.push('/login')
        return Promise.reject(error)
      }

      try {
        const response = await axios.post<ApiResponse>('/api/auth/refresh', {
          refreshToken
        })

        if (response.data.code === 200) {
          const { accessToken, refreshToken: newRefreshToken } = response.data.data
          setTokens(accessToken, newRefreshToken)
          processQueue(null, accessToken)

          originalRequest.headers.Authorization = `Bearer ${accessToken}`
          return service(originalRequest)
        } else {
          processQueue(new Error('Refresh failed'), null)
          clearTokens()
          router.push('/login')
          return Promise.reject(error)
        }
      } catch (refreshError) {
        processQueue(refreshError, null)
        clearTokens()
        router.push('/login')
        return Promise.reject(refreshError)
      } finally {
        isRefreshing = false
      }
    }

    return Promise.reject(error)
  }
)

export default service
