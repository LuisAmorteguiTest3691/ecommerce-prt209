import { http } from '@/modules/common/http/httpClient'

import type { LoginRequest, LoginResponse, SignUpRequest } from '../types/auth.types'

export const authApi = {
  signIn(request: LoginRequest) {
    return http.post<LoginResponse>('/security/user/signin', request)
  },
  signUp(request: SignUpRequest) {
    return http.post<boolean>('/security/user/signup', request)
  },
}
