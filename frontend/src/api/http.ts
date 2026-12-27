import axios, { type AxiosRequestConfig } from 'axios'
import { ElMessage } from 'element-plus'
import { clearSession, getToken } from '@/utils/session'

interface ApiEnvelope<T = unknown> {
  code: number
  message: string
  data: T
  timestamp?: number
}

const http = axios.create({
  baseURL: '/api',
  timeout: 15000,
  headers: { 'Content-Type': 'application/json' },
})

http.interceptors.request.use((config) => {
  const token = getToken()
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

function redirectToLogin() {
  clearSession()
  if (window.location.pathname === '/login') return
  const redirect = encodeURIComponent(window.location.pathname + window.location.search)
  window.location.assign(`/login?redirect=${redirect}`)
}

http.interceptors.response.use(
  (response) => {
    const body = response.data as ApiEnvelope
    if (body && typeof body.code === 'number') {
      if (body.code === 200) return body.data as never
      if (body.code === 401) {
        redirectToLogin()
      }
      ElMessage.error(body.message || '操作未完成，请稍后重试')
      return Promise.reject(new Error(body.message || '请求失败'))
    }
    return response.data as never
  },
  (error) => {
    const status = error?.response?.status
    const message = error?.response?.data?.message
    const url: string = error?.config?.url || ''
    const isAuthEntry = url.includes('/auth/login') || url.includes('/auth/register')
    if (status === 401 && !isAuthEntry) {
      ElMessage.error(message || '登录状态已失效，请重新登录')
      redirectToLogin()
      return Promise.reject(error)
    }
    if (status === 403) {
      ElMessage.error(message || '没有权限执行此操作')
    } else if (error.code === 'ECONNABORTED') {
      ElMessage.error('请求超时，请检查后端服务后重试')
    } else if (!isAuthEntry) {
      ElMessage.error(message || '服务连接失败，请稍后重试')
    }
    return Promise.reject(error)
  },
)

export const api = {
  get<T>(url: string, params?: Record<string, unknown>, config?: AxiosRequestConfig): Promise<T> {
    return http.get(url, { params, ...config }) as unknown as Promise<T>
  },
  post<T>(url: string, data?: unknown, config?: AxiosRequestConfig): Promise<T> {
    return http.post(url, data, config) as unknown as Promise<T>
  },
  put<T>(url: string, data?: unknown): Promise<T> {
    return http.put(url, data) as unknown as Promise<T>
  },
  patch<T>(url: string, data?: unknown): Promise<T> {
    return http.patch(url, data) as unknown as Promise<T>
  },
  delete<T>(url: string, config?: AxiosRequestConfig): Promise<T> {
    return http.delete(url, config) as unknown as Promise<T>
  },
}
