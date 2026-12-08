import { createPinia, setActivePinia } from 'pinia'
import { beforeEach, describe, expect, it, vi } from 'vitest'

import { tokenStorage } from '@/modules/common/http/tokenStorage'

import { authApi } from '../../api/authApi'
import type { LoginResponse } from '../../types/auth.types'
import { useAuthStore } from '../auth.store'

vi.mock('../../api/authApi', () => ({
  authApi: {
    signIn: vi.fn<typeof authApi.signIn>(),
    signUp: vi.fn<typeof authApi.signUp>(),
  },
}))

const customer: LoginResponse = {
  token: 'token-cliente',
  email: 'cliente1@correo.com',
  userName: 'cliente1',
  userId: 7,
  roles: ['CUSTOMER'],
}

function signInResult(response: LoginResponse) {
  return { message: 'ok', statusCode: 200, response, success: true, timestamp: '' }
}

describe('useAuthStore', () => {
  beforeEach(() => {
    localStorage.clear()
    vi.clearAllMocks()
    setActivePinia(createPinia())
  })

  it('inicia sin sesión cuando no hay datos guardados', () => {
    const store = useAuthStore()

    expect(store.user).toBeNull()
    expect(store.isAuthenticated).toBe(false)
    expect(store.isAdmin).toBe(false)
  })

  it('inicia sesión, guarda el token y el usuario', async () => {
    vi.mocked(authApi.signIn).mockResolvedValue(signInResult(customer))
    const store = useAuthStore()

    await store.login({ email: customer.email, password: 'Cliente#2026' })

    expect(store.isAuthenticated).toBe(true)
    expect(store.isAdmin).toBe(false)
    expect(tokenStorage.get()).toBe('token-cliente')
    expect(JSON.parse(localStorage.getItem('ecommerce.user') ?? '{}')).toEqual(customer)
  })

  it('reconoce al administrador por su rol', async () => {
    vi.mocked(authApi.signIn).mockResolvedValue(signInResult({ ...customer, roles: ['ADMIN'] }))
    const store = useAuthStore()

    await store.login({ email: 'admin@ecommerce.com', password: 'Admin#2026' })

    expect(store.isAdmin).toBe(true)
  })

  it('registra la cuenta y luego inicia sesión con las mismas credenciales', async () => {
    vi.mocked(authApi.signUp).mockResolvedValue({ ...signInResult(customer), response: true })
    vi.mocked(authApi.signIn).mockResolvedValue(signInResult(customer))
    const store = useAuthStore()

    await store.register({
      userName: 'cliente1',
      email: customer.email,
      password: 'Cliente#2026',
      passwordConfirm: 'Cliente#2026',
    })

    expect(authApi.signUp).toHaveBeenCalledOnce()
    expect(authApi.signIn).toHaveBeenCalledWith({
      email: customer.email,
      password: 'Cliente#2026',
    })
    expect(store.isAuthenticated).toBe(true)
  })

  it('no inicia sesión si el registro falla', async () => {
    vi.mocked(authApi.signUp).mockRejectedValue({ statusCode: 400, message: 'duplicado' })
    const store = useAuthStore()

    await expect(
      store.register({
        userName: 'cliente1',
        email: customer.email,
        password: 'Cliente#2026',
        passwordConfirm: 'Cliente#2026',
      }),
    ).rejects.toEqual({ statusCode: 400, message: 'duplicado' })
    expect(authApi.signIn).not.toHaveBeenCalled()
    expect(store.isAuthenticated).toBe(false)
  })

  it('cierra sesión y borra los datos guardados', async () => {
    vi.mocked(authApi.signIn).mockResolvedValue(signInResult(customer))
    const store = useAuthStore()
    await store.login({ email: customer.email, password: 'Cliente#2026' })

    store.logout()

    expect(store.isAuthenticated).toBe(false)
    expect(tokenStorage.get()).toBeNull()
    expect(localStorage.getItem('ecommerce.user')).toBeNull()
  })

  it('recupera la sesión guardada al recargar la página', () => {
    tokenStorage.set('token-cliente')
    localStorage.setItem('ecommerce.user', JSON.stringify(customer))

    expect(useAuthStore().user).toEqual(customer)
  })

  it('ignora el usuario guardado si ya no hay token', () => {
    localStorage.setItem('ecommerce.user', JSON.stringify(customer))

    expect(useAuthStore().isAuthenticated).toBe(false)
  })
})
