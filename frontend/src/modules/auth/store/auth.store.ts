import { defineStore } from 'pinia'
import { computed, ref } from 'vue'

import { tokenStorage } from '@/modules/common/http/tokenStorage'

import { authApi } from '../api/authApi'
import type { LoginRequest, LoginResponse, SignUpRequest } from '../types/auth.types'

const USER_KEY = 'ecommerce.user'

function loadUser(): LoginResponse | null {
  const saved = localStorage.getItem(USER_KEY)
  if (!saved || !tokenStorage.get()) {
    return null
  }
  return JSON.parse(saved) as LoginResponse
}

export const useAuthStore = defineStore('auth', () => {
  const user = ref<LoginResponse | null>(loadUser())

  const isAuthenticated = computed(() => user.value !== null)
  const isAdmin = computed(() => user.value?.roles.includes('ADMIN') ?? false)

  async function login(request: LoginRequest) {
    const result = await authApi.signIn(request)
    tokenStorage.set(result.response.token)
    localStorage.setItem(USER_KEY, JSON.stringify(result.response))
    user.value = result.response
  }

  async function register(request: SignUpRequest) {
    await authApi.signUp(request)
    await login({ email: request.email, password: request.password })
  }

  function logout() {
    tokenStorage.clear()
    localStorage.removeItem(USER_KEY)
    user.value = null
  }

  return { user, isAuthenticated, isAdmin, login, register, logout }
})
