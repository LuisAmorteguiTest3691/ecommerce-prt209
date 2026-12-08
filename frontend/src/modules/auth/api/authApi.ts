import { http } from '@/modules/common/http/httpClient'

import type { LoginRequest, LoginResponse } from '../types/auth.types'

export const authApi = {
  signIn(request: LoginRequest) {
    return http.post<LoginResponse>('/security/user/signin', request)
  },
}
