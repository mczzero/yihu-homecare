import { computed, ref } from 'vue'
import { defineStore } from 'pinia'
import { api } from '@/api/http'
import type { LoginResponse, UserInfo } from '@/types'
import { clearSession, getStoredUser, getToken, saveSession } from '@/utils/session'

export const useUserStore = defineStore('user', () => {
  const token = ref(getToken())
  const user = ref<UserInfo | null>(getStoredUser())
  const isLoggedIn = computed(() => Boolean(token.value))
  const isAdmin = computed(() => user.value?.role === 'ADMIN')
  const isStaff = computed(() => user.value?.role === 'STAFF')

  function setSession(nextToken: string, nextUser: UserInfo) {
    token.value = nextToken
    user.value = nextUser
    saveSession(nextToken, nextUser)
  }

  async function login(account: string, password: string) {
    const data = await api.post<LoginResponse>('/auth/login', { account, password })
    setSession(data.token, data.user)
    return data.user
  }

  async function register(payload: { username: string; phone: string; password: string; nickname: string }) {
    const data = await api.post<LoginResponse>('/auth/register', payload)
    setSession(data.token, data.user)
    return data.user
  }

  async function fetchMe() {
    if (!token.value) return null
    const data = await api.get<UserInfo>('/auth/me')
    user.value = data
    saveSession(token.value, data)
    return data
  }

  function updateLocalUser(next: UserInfo) {
    user.value = next
    if (token.value) saveSession(token.value, next)
  }

  async function logout() {
    if (token.value) {
      try {
        await api.post('/auth/logout')
      } catch {
        // 即使 Redis 不可用或令牌已失效，也始终清理本地登录态
      }
    }
    token.value = ''
    user.value = null
    clearSession()
  }

  return { token, user, isLoggedIn, isAdmin, isStaff, setSession, login, register, fetchMe, updateLocalUser, logout }
})
